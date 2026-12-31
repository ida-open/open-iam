"""Grenzfälle der Profilwahl ohne Dienste oder künstlichen Speicherdruck."""
import json
import os
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parent))
import embedded
from embedded import GIB, ONE, TWO, demand, select


class Auswahl(unittest.TestCase):
    def setUp(self):
        self.total = 32 * GIB
        self.single = demand(ONE)[1]
        self.double = demand(TWO)[1]

    def choose(self, free, held=(), parallel=True, trial=False, waiting=False):
        return select(held, self.total, free + 2 * GIB, parallel, trial, waiting)

    def test_exact_available(self):
        self.assertIsNone(self.choose(self.single - 1))
        self.assertIs(ONE, self.choose(self.single))
        self.assertIs(ONE, self.choose(self.double - 1))
        self.assertIs(TWO, self.choose(self.double))

    def test_approval_and_control(self):
        self.assertIs(ONE, self.choose(self.double, parallel=False))
        self.assertIsNone(self.choose(self.single, trial=True))
        self.assertIs(TWO, self.choose(self.double, trial=True))

    def test_priority_and_release(self):
        self.assertIsNone(self.choose(self.double, waiting=True))
        self.assertIsNone(self.choose(self.double, [(100, 25 * GIB)]))
        self.assertIs(ONE, self.choose(self.double, [(100, 14 * GIB)]))
        self.assertIs(TWO, self.choose(self.double, [(100, 13 * GIB)]))

    def test_cpu_oversubscription(self):
        self.assertIs(TWO, self.choose(self.double, [(100000, GIB)]))

    def test_too_small(self):
        self.total = self.single + 2 * GIB - 1
        with self.assertRaisesRegex(RuntimeError, "RAM-Fehlbedarf 1 Bytes"):
            self.choose(self.single)

    def test_profiles_include_services_and_controller(self):
        self.assertEqual(self.single, 8 * GIB + GIB // 4)
        self.assertEqual(self.double, 16 * GIB + GIB // 4)
        for profile in (ONE, TWO):
            self.assertTrue(all(cpu > 0 and ram > 0 for cpu, ram in profile))


class Reservierung(unittest.TestCase):
    def setUp(self):
        area = tempfile.TemporaryDirectory()
        self.addCleanup(area.cleanup)
        self.state = Path(area.name)
        self.identity = embedded.owner(os.getpid())
        self.enterContext(patch.object(embedded, "STATE", self.state))
        self.enterContext(patch.object(embedded, "PROFILE", self.state / "proof"))
        self.enterContext(patch.object(embedded, "REPORT", self.state))
        self.capacity = self.enterContext(patch.object(embedded, "capacity", return_value=(200, 32 * GIB, 30 * GIB)))
        self.sleep = self.enterContext(patch.object(embedded.time, "sleep", side_effect=AssertionError("Warten")))

    def test_profile_binding(self):
        with patch.object(embedded, "call", return_value="tree") as command, \
                patch.object(embedded, "clean", return_value=True) as clean:
            current = embedded.profile(*self.capacity.return_value[:2])

            def choose(expected, **changes):
                embedded.PROFILE.write_text(json.dumps({**current, **changes}))
                self.assertIs(embedded.book("auto", "auto", False), expected)
                self.assertEqual(embedded.read_slot(self.state / "auto.json"), demand(expected))
                embedded.reserve(self.state, "auto", [], None, None, release=True)

            choose(TWO)
            for key, value in (("ram", 31 * GIB), ("cpu", 300), ("boot", "other"), ("parts", [])):
                with self.subTest(key=key):
                    choose(ONE, **{key: value})
            command.return_value = "other"
            choose(ONE)
            command.return_value = "tree"
            clean.return_value = False
            choose(ONE)

    def test_competing_starts(self):
        import fcntl
        import multiprocessing

        def capacity():
            with (self.state / "lock").open("a") as lock:
                with self.assertRaises(BlockingIOError):
                    fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
            return 200, demand(TWO)[1] + 2 * GIB, 30 * GIB

        context = multiprocessing.get_context("fork")
        barrier = context.Barrier(2)
        self.capacity.side_effect = capacity
        self.sleep.side_effect = BlockingIOError("Warten")

        def attempt(name):
            barrier.wait(timeout=10)
            try:
                result = embedded.book(name, "trial", False)
                self.assertIs(result, TWO)
                status = 0
            except BlockingIOError as error:
                self.assertEqual(str(error), "Warten")
                status = 2
            barrier.wait(timeout=10)
            raise SystemExit(status)

        jobs = [context.Process(target=attempt, args=(name,)) for name in ("left", "right")]
        for job in jobs:
            job.start()
        for job in jobs:
            job.join(timeout=15)
        self.assertEqual(sorted(job.exitcode for job in jobs), [0, 2])
        self.assertEqual(len(list(self.state.glob("*.json"))), 1)

    def test_shared_resources(self):
        def row(name, port):
            return {"Name": "/" + name + "-postgres-1",
                    "Config": {"Labels": {"com.docker.compose.project": name}},
                    "HostConfig": {"NanoCpus": 2000000000, "Memory": GIB},
                    "State": {"Pid": os.getpid(), "OOMKilled": False},
                    "Mounts": [{"Source": "/" + name, "RW": True}],
                    "NetworkSettings": {"Networks": {name: {"NetworkID": name}},
                                        "Ports": {"5432/tcp": [{"HostPort": port}]}}}

        first, second = row("probe", "32000"), row("probe-g2", "32001")

        def inspect():
            with patch.object(embedded, "call", side_effect=["a b", json.dumps([first, second])]), \
                    patch.object(embedded, "sample", return_value={}):
                embedded.inspect_services("probe", 2, {})

        inspect()
        for field in ("Mounts", "Networks", "Ports"):
            left, right = ((first, second) if field == "Mounts" else
                           (first["NetworkSettings"], second["NetworkSettings"]))
            with self.subTest(field=field), patch.dict(right, {field: left[field]}):
                with self.assertRaisesRegex(RuntimeError, "Gemeinsam genutzte Testressource"):
                    inspect()

    def test_priority(self):
        waiting = self.state / "closure.waiting"
        waiting.write_text(json.dumps(self.identity))
        self.sleep.side_effect = lambda _: waiting.unlink()
        self.assertIs(embedded.book("first", "auto", False), ONE)
        self.sleep.assert_called_once()
        self.assertEqual(self.capacity.call_count, 2)

    def test_other_target(self):
        slot = self.state / "impl-fremder-e2e.json"
        slot.write_text(json.dumps(dict(owner=self.identity, limits=demand(ONE))))
        self.sleep.side_effect = lambda _: slot.unlink()
        self.assertIs(embedded.book("first", "trial", True), TWO)
        self.sleep.assert_called_once()
        self.assertFalse((self.state / "first.waiting").exists())

    def test_empty_samples(self):
        with self.assertRaisesRegex(RuntimeError, "Schemagenerators"):
            embedded.check_samples(dict(build={}, control={}), "probe", 2)

    def test_incomplete_ids(self):
        ids = self.state / "generators"
        ids.mkdir()
        (ids / "generate").write_text("a" * 64)
        (ids / "migrate").write_text("b" * 64)
        for value in ("", "b" * 63, "a" * 64):
            (ids / "third").write_text(value)
            self.assertEqual(len(embedded.generator_ids()), 2)
            with self.assertRaisesRegex(RuntimeError, "Generator-ID"):
                embedded.generator_ids(complete=True)

    def test_remaining_files(self):
        with patch.object(embedded, "scope_of", return_value=self.state / "control.scope"):
            (self.state / "first.work").write_text(str(self.state))
            with self.assertRaisesRegex(RuntimeError, "Arbeitsverzeichnis"):
                embedded.check_cleanup("first", "probe", None)

    def test_missing_archive(self):
        projects = self.state / "archives"
        projects.mkdir()
        for project in ("probe", "probe-g2-iam-12345678"):
            (projects / project).write_text(project)
        stats = dict.fromkeys(("control", "build", "schema-a", "schema-b",
                               "/probe-postgres-1", "/probe-g2-postgres-1", "/probe-archive-1"))
        with patch.object(embedded, "generator_ids", return_value={"a", "b"}):
            with self.assertRaisesRegex(RuntimeError, "Archiv"):
                embedded.check_samples(stats, "probe", 2)
            stats["/probe-g2-iam-12345678-archive-1"] = {}
            embedded.check_samples(stats, "probe", 2)

    def test_start_failure(self):
        proof = self.state / "lauf.tsv"
        proof.write_text("runId\told\nexit\t0\n")
        self.enterContext(patch.object(embedded, "scope_of", return_value=self.state / "control.scope"))
        self.enterContext(patch.object(embedded.sp, "Popen", side_effect=OSError("Startfehler")))
        with self.assertRaisesRegex(OSError, "Startfehler"):
            embedded.execute("serial", False)
        self.assertNotIn("exit", embedded.metadata())
        self.assertFalse(list(self.state.glob("*.json")))

    def test_cleanup_failure(self):
        def finish(*args):
            (self.state / "lauf.tsv").write_text("runId\tnew\n")
            (self.state / "group-1.tsv").touch()
            return {"metadata": embedded.metadata()}
        self.enterContext(patch.object(embedded, "scope_of", return_value=self.state / "control.scope"))
        self.enterContext(patch.object(embedded.sp, "Popen"))
        self.enterContext(patch.object(embedded, "monitor", side_effect=finish))
        self.enterContext(patch.object(embedded, "cases", return_value=["case"]))
        self.enterContext(patch.object(embedded, "resources", return_value={"schema-generator"}))
        with self.assertRaisesRegex(RuntimeError, "Reste der Testumgebung"):
            embedded.execute("serial", False)
        self.assertNotIn("exit", embedded.metadata())
        self.assertEqual(len(list(self.state.glob("*.json"))), 1)


if __name__ == "__main__":
    unittest.main()
