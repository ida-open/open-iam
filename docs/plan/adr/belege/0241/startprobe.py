"""Grenzfälle der Profilwahl ohne Dienste oder künstlichen Speicherdruck."""
import contextlib
import errno
import io
import json
import os
import re
import shutil
import signal
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parent))
import embedded
from embedded import GIB, ONE, TWO, demand, select

MIB = GIB // 1024
budget_reserve = embedded.reserve
SOURCE = embedded.ROOT
QUELLSATZ = "referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/"
# Soll der festen Bindung, unabhängig von der Liste im Runner.
GEBUNDEN = ("tools/repo/durchstich.sh", "tools/repo/durchstich-schema.sh", "tools/repo/e2e-lauf.sh",
            "tools/repo/gradle.sh", "gradle.properties", "build-logic/src/main/kotlin/openiam.library.gradle.kts",
            "referenzanwendung/build.gradle.kts", "referenzanwendung/compose.yaml",
            "referenzanwendung/compose-archive.yaml", QUELLSATZ + "EmbeddedInventory.kt",
            QUELLSATZ.replace("durchstich", "test") + "EmbeddedResultCheck.kt",
            "docs/plan/adr/belege/0239/budget.py", "docs/plan/adr/belege/0241/embedded.py")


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
        self.assertIs(ONE, self.choose(self.double, [(100, 23 * GIB)]))
        self.assertIs(TWO, self.choose(self.double, [(100, 22 * GIB)]))

    def test_cpu_oversubscription(self):
        self.assertIs(TWO, self.choose(self.double, [(100000, GIB)]))

    def test_too_small(self):
        self.total = self.single + 2 * GIB - 1
        with self.assertRaisesRegex(RuntimeError, "RAM-Fehlbedarf 1 Bytes"):
            self.choose(self.single)

    def test_profiles_include_services_and_controller(self):
        self.assertEqual(self.single, 5760 * MIB)
        self.assertEqual(self.double, 8 * GIB)
        for profile in (ONE, TWO):
            self.assertTrue(all(cpu > 0 and ram > 0 for cpu, ram in profile))

    def test_limits_match_services(self):
        def limits(path, pattern):
            found = re.findall(pattern, (SOURCE / path).read_text())
            self.assertEqual(len(found), 1, path)
            ram, unit, cpu = found[0]
            return int(cpu) * 100, int(ram) * {"g": GIB, "m": MIB}[unit]

        service = r"mem_limit: (\d+)([gm])\s+cpus: (\d+)"
        postgres = limits("referenzanwendung/compose.yaml", service)
        archive = limits("referenzanwendung/compose-archive.yaml", service)
        generator = limits("tools/repo/durchstich-schema.sh", r"--memory (\d+)([gm]) --cpus (\d+)")
        probe = limits(QUELLSATZ + "DerivedSchemaProbe.kt", r'"--memory", "(\d+)([gm])", "--cpus", "(\d+)"')
        self.assertEqual(generator, probe)
        group = [postgres] + [archive] * 4
        self.assertEqual(ONE[1:], [*group, generator, embedded.CONTROL])
        self.assertEqual(TWO[1:], [*group, *group, generator, generator, embedded.CONTROL])
        self.assertEqual(embedded.GENERATOR, generator)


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
        with patch.object(embedded, "profile", return_value=dict(ram=1, cpu=1)) as profile, \
                patch.object(embedded, "clean", return_value=True) as clean:
            embedded.PROFILE.write_text(json.dumps(profile.return_value))
            self.assertEqual(embedded.deviations(1, 1), [])
            clean.return_value = False
            self.assertEqual(embedded.deviations(1, 1), ["geänderter Arbeitsbaum"])
            embedded.PROFILE.unlink()
            self.assertEqual(embedded.deviations(1, 1), ["kein Freigabelauf"])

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
                with self.assertRaisesRegex(embedded.Violation, "Gemeinsam genutzte Testressource"):
                    inspect()

    def test_vanished_process(self):
        read = Path.read_text
        run, generator = "openiam-durchstich-1-1", "a" * 64
        (self.state / "generators").mkdir()
        (self.state / "generators" / "generate").write_text(generator)
        rows = [{"Name": run + "-postgres-1", "HostConfig": {"NanoCpus": 2000000000, "Memory": GIB},
                 "Config": {"Labels": {"com.docker.compose.project": run, "openiam.embedded": run}},
                 "State": {"Pid": os.getpid(), "OOMKilled": False}}]

        def call(*args):
            return json.dumps(rows) if args[1] == "inspect" else generator if "name=^/" + run + "-" in args else ""

        for place in ("cgroup", "cpu.max"):
            for code in (errno.ENOENT, errno.ESRCH, errno.ENODEV, errno.EACCES):
                def fail(path, *args, **kwargs):
                    if path.name == place:
                        raise OSError(code, os.strerror(code))
                    return read(path, *args, **kwargs)

                with self.subTest(place=place, code=errno.errorcode[code]), \
                        patch.object(embedded, "call", side_effect=call), patch.object(Path, "read_text", fail):
                    denied = code == errno.EACCES
                    stats, finished = {}, set()
                    with self.assertRaises(PermissionError) if denied else contextlib.nullcontext():
                        embedded.inspect_generators(run, 1, stats, finished)
                    with self.assertRaises(PermissionError) if denied else contextlib.nullcontext():
                        embedded.inspect_services(run, 1, stats)
                    self.assertEqual((stats, finished), ({}, set() if denied else {generator}))

    def test_vanished_scope_in_cleanup(self):
        read = Path.read_text
        for code in (errno.ENOENT, errno.ESRCH, errno.ENODEV, errno.EACCES):
            def fail(path, *args, **kwargs):
                if path.name == "cgroup.events":
                    raise OSError(code, os.strerror(code))
                return read(path, *args, **kwargs)

            denied = code == errno.EACCES
            with self.subTest(code=errno.errorcode[code]), patch.object(Path, "read_text", fail), \
                    self.assertRaises(PermissionError) if denied else contextlib.nullcontext():
                embedded.check_cleanup("probe", None, None)

    def test_vanished_waiting_owner(self):
        for error in (FileNotFoundError, ProcessLookupError):
            with self.subTest(error=error.__name__):
                entry = self.state / "beendet.waiting"
                entry.write_text(json.dumps([0, *self.identity[1:]]))

                def owner(pid):
                    if pid == 0:
                        raise error
                    return self.identity

                with patch.object(embedded, "owner", side_effect=owner):
                    self.assertIs(embedded.book("first", "trial", False), TWO)
                self.assertFalse(entry.exists())
                self.sleep.assert_not_called()
                (self.state / "first.json").unlink()

    def test_unmeasured_generator(self):
        ids = self.state / "generators"
        ids.mkdir()
        (self.state / "archives" / "lauf-iam-0").mkdir(parents=True)
        for name, value in (("generate", "a" * 64), ("migrate", "b" * 64)):
            (ids / name).write_text(value)
        stats = dict.fromkeys(("build", "control", "/lauf-postgres-1", "/lauf-iam-0-archive-1",
                               "schema-" + "a" * 64, "schema-" + "b" * 64), {})
        embedded.check_samples(stats, "lauf", 1)
        for value in ("a" * 64, "b" * 64):
            with self.subTest(value=value[0]), self.assertRaisesRegex(RuntimeError, "Schemagenerators"):
                embedded.check_samples({key: row for key, row in stats.items() if key != "schema-" + value}, "lauf", 1)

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


class Geltung(unittest.TestCase):
    """Bindung der Freigabe an einem gestellten git-Baum mit den Dateien des Repositorys."""

    def setUp(self):
        area = tempfile.TemporaryDirectory()
        self.addCleanup(area.cleanup)
        self.root, self.state = Path(area.name, "baum"), Path(area.name, "ablage")
        self.state.mkdir()
        self.enterContext(patch.object(embedded, "ROOT", self.root))
        self.enterContext(patch.object(embedded, "STATE", self.state))
        self.enterContext(patch.object(embedded, "PROFILE", self.state / "proof"))
        self.enterContext(patch.object(embedded, "capacity", return_value=(200, 32 * GIB, 30 * GIB)))
        names = ("ArchivePostgresFixture", "DerivedSchemaProbe", "EmbeddedSession", "KeycloakDurchstichTest",
                 "GanzerWegTest", "RuleActivationProcessTest", "AuftragsdurchsatzMessung")
        for path in (*GEBUNDEN, *(QUELLSATZ + name + ".kt" for name in names)):
            (self.root / path).parent.mkdir(parents=True, exist_ok=True)
            shutil.copy(SOURCE / path, self.root / path)
        (self.root / "Makefile").write_text("include repo.mk\n")
        (self.root / "repo.mk").write_text("e2e-embedded:\n\t@bash tools/repo/durchstich.sh\nandere:\n\t@true\n")
        self.git("init", "-q")
        self.commit()
        embedded.PROFILE.write_text(json.dumps(embedded.profile(200, 32 * GIB)))

    def git(self, *args):
        subprocess.run(["git", "-c", "user.name=probe", "-c", "user.email=probe@test.invalid",
                        "-c", "core.hooksPath=/dev/null", *args], cwd=self.root, check=True)

    def commit(self):
        self.git("add", "-A")
        self.git("commit", "-q", "--allow-empty", "-m", "Stand")

    def change(self, path, old=None, new=None):
        file = self.root / path
        text = file.read_text() if file.exists() else ""
        if old is not None:
            self.assertIn(old, text)
        file.write_text(text + "\n// geändert\n" if old is None else text.replace(old, new))
        self.commit()

    def choose(self, expected, *named):
        output = io.StringIO()
        with contextlib.redirect_stdout(output):
            parts = embedded.book("lauf", "auto", False)
        (self.state / "lauf.json").unlink()
        self.assertEqual(parts, expected, output.getvalue())
        reason = "keine Freigabe: " + ", ".join(named) + " [(" if named else "Profil Freigabe "
        self.assertIn(reason, output.getvalue())

    def test_tests_keep_approval(self):
        self.choose(TWO)
        self.change(QUELLSATZ + "RuleActivationProcessTest.kt")
        self.change(QUELLSATZ + "NeuerTest.kt")
        self.change("repo.mk", "@true", "@false")
        self.choose(TWO)

    def test_uninvolved_files(self):
        for name in ("KeycloakDurchstichTest", "GanzerWegTest", "RuleActivationProcessTest",
                     "AuftragsdurchsatzMessung"):
            self.change(QUELLSATZ + name + ".kt")
        self.change(QUELLSATZ + "GanzerWegTest.kt", '@Tag("ganzer-weg")', '@Tag("ganzer-weg") // "docker"')
        self.choose(TWO)

    def test_bound_files(self):
        services = ("ArchivePostgresFixture", "DerivedSchemaProbe", "EmbeddedSession")
        for path in (*GEBUNDEN, *(QUELLSATZ + name + ".kt" for name in services)):
            with self.subTest(path=path):
                self.change(path)
                self.choose(ONE, path)
                self.git("reset", "-q", "--hard", "HEAD~1")
                self.choose(TWO)

    def test_machine_limits_and_target(self):
        for key, capacity in (("cpu", (100, 32 * GIB, 30 * GIB)), ("ram", (200, 31 * GIB, 30 * GIB))):
            with self.subTest(key=key), patch.object(embedded, "capacity", return_value=capacity):
                self.choose(ONE, key)
        with self.subTest(key="boot"), patch.object(embedded, "owner", return_value=[1, 1, "anderer Start"]):
            self.choose(ONE, "boot")
        with self.subTest(key="parts"), patch.object(embedded, "TWO", [(600, 4 * GIB), *TWO[1:]]):
            self.choose(ONE, "parts")
        with self.subTest(key="target"):
            self.change("repo.mk", "durchstich.sh", "durchstich.sh anders")
            self.choose(ONE, "target")

    def test_service_files_by_content(self):
        new, bound = QUELLSATZ + "NeuerDienst.kt", QUELLSATZ + "ArchivePostgresFixture.kt"
        (self.root / new).write_text('val befehl = listOf("docker", "run")\n')
        self.commit()
        self.choose(ONE, new)
        (self.root / new).unlink()
        self.change(bound, '"docker"', '"podman"')
        self.choose(ONE, bound)

    def test_changed_worktree(self):
        (self.root / "neu.txt").write_text("lokal")
        self.choose(ONE, "geänderter Arbeitsbaum")


class Erloeschen(unittest.TestCase):
    """Freigabe und Kontrolle über echte Läufe von execute und monitor mit gestelltem Target und Docker."""

    def setUp(self):
        area = tempfile.TemporaryDirectory()
        self.addCleanup(area.cleanup)
        self.state = Path(area.name)
        self.report = self.state / "bericht"
        self.proof = self.state / "proof"
        self.proof.write_text("{}")
        self.output = io.StringIO()
        self.enterContext(contextlib.redirect_stdout(self.output))
        for name, value in dict(STATE=self.state, PROFILE=self.proof, REPORT=self.report).items():
            self.enterContext(patch.object(embedded, name, value))
        self.capacity = self.enterContext(patch.object(embedded, "capacity", return_value=(200, 32 * GIB, 30 * GIB)))
        self.enterContext(patch.object(embedded, "deviations", return_value=[]))
        self.digest = self.enterContext(patch.object(embedded, "digest", return_value="sha256:a"))
        self.enterContext(patch.object(embedded, "call", side_effect=self.docker))
        self.enterContext(patch.object(embedded, "cases", return_value=["fall"]))
        self.enterContext(patch.object(embedded, "check_samples"))
        self.enterContext(patch.object(embedded, "scope_of", side_effect=self.scope_of))
        self.sleep = self.enterContext(patch.object(embedded.time, "sleep", side_effect=self.no_queue))
        self.popen = subprocess.Popen
        self.enterContext(patch.object(embedded.sp, "Popen", side_effect=self.start))
        self.release = self.enterContext(patch.object(embedded, "reserve", side_effect=self.released))
        self.addCleanup(signal.signal, signal.SIGTERM, signal.signal(signal.SIGTERM, embedded.interrupted))
        self.rows, self.at_release, self.runs = [], None, []
        self.cgroup("steuerung", embedded.CONTROL)
        self.count = 0

    @staticmethod
    def no_queue(seconds):
        """Nur der Abbau darf kurz warten. Warten auf den Platz ist hier ein Fehler."""
        if seconds != 0.1:
            raise AssertionError("Warten")

    def docker(self, *args):
        if args[1] == "inspect" and len(args[2]) == 64:
            self.cgroup(args[2], embedded.GENERATOR, self.case.get("schema_oom", 0))
            return json.dumps([{"Config": {"Labels": {"openiam.embedded": "openiam-durchstich-1-1"}},
                                "State": {"Pid": args[2], "OOMKilled": self.case.get("generator_killed", False)}}])
        if args[1] == "inspect":
            return json.dumps(self.rows)
        if args[1:3] == ("container", "ls"):
            return self.case.get("container", "")
        return " ".join(row["Name"] for row in self.rows) if args[1:3] == ("ps", "-q") else ""

    def scope_of(self, pid):
        return self.state / ("steuerung" if pid == "self" else pid)

    def released(self, *args, **kwargs):
        self.at_release = self.proof.exists(), self.control()
        return budget_reserve(*args, **kwargs)

    def control(self):
        return "kontrolle" in embedded.metadata()

    def cgroup(self, name, limits, oom=0):
        path = self.state / name
        path.mkdir(exist_ok=True)
        cpu, ram = limits
        for file, text in {"cpu.max": f"{cpu * 1000} 100000", "memory.max": str(ram), "memory.peak": "1",
                           "cpu.stat": "usage_usec 1\nthrottled_usec 0",
                           "memory.events": f"oom_kill {oom}"}.items():
            (path / file).write_text(text + "\n")

    def service(self, name, limits=(200, GIB), port="1"):
        self.cgroup(name, limits)
        self.rows.append({"Name": name, "Config": {"Labels": {"com.docker.compose.project": name}},
                          "HostConfig": {"NanoCpus": limits[0] * 10_000_000, "Memory": limits[1]},
                          "State": {"Pid": name, "OOMKilled": False}, "Mounts": [],
                          "NetworkSettings": {"Networks": {}, "Ports": {"5432/tcp": [{"HostPort": port}]}}})

    def start(self, args, env, **kwargs):
        """Gestelltes Target: Laufnachweis, Scope, Gruppen und ein Prozess mit eigenem Abbau."""
        name, case = env["OPENIAM_EMBEDDED_CONTROL"], self.case
        parts = TWO if "OPENIAM_EMBEDDED_SLOT" in env else ONE
        self.runs.append(parts)
        self.cgroup(name + ".scope", case.get("limits", parts[0]), case.get("oom", 0))
        if case.get("populated"):
            (self.state / (name + ".scope") / "cgroup.events").write_text("populated 1\n")
        work = self.state / (name + ".verzeichnis")
        work.mkdir()
        (self.state / (name + ".work")).write_text(str(work))
        if case.get("report", True):
            shutil.rmtree(self.report, ignore_errors=True)
            self.report.mkdir()
            self.count += 1
            (self.report / "lauf.tsv").write_text(
                f"runId\topeniam-durchstich-1-{self.count}\nartifactDigest\t{self.digest.return_value}\n")
            (self.report / "generators").mkdir()
            for number in range(case.get("generators", 0)):
                (self.report / "generators" / str(number)).write_text(str(number) * 64)
            for group in range(2 if parts == TWO else 1):
                (self.report / f"group-{group + 1}.tsv").touch()
        if parts == TWO:
            (self.state / (name + ".used")).mkdir()
            if case.get("begin", True):
                (work / "2").mkdir()
                (work / "2" / "project").touch()
                if case.get("events", True):
                    (work / "2" / "events").write_text("start\t\n")
        clean = "true" if case.get("rest") else f'rm -rf "{work}"'
        term = f"kill -TERM {os.getpid()}; sleep 20 & wait" if case.get("term") else ""
        script = f"""trap '{clean}; exit 143' TERM
echo bereit
exec >&-
sleep 0.6 & wait
{term}
{clean}
exit {case.get('exit', 0)}"""
        proc = self.popen(["bash", "-c", script], stdout=subprocess.PIPE, start_new_session=True)
        proc.stdout.readline()
        proc.stdout.close()
        if case.get("stuck"):
            wait = proc.wait
            self.addCleanup(wait)

            def stuck(timeout=None):
                if timeout == 45:
                    raise subprocess.TimeoutExpired("target", timeout)
                return wait(timeout)

            proc.wait = stuck
        return proc

    def run_case(self, error=None, mode="auto", **case):
        self.case = case
        with self.assertRaises(error) if error else contextlib.nullcontext():
            embedded.execute(mode, False)
        return self.runs[-1]

    def assertState(self, approval, control):
        self.assertEqual((self.proof.exists(), self.control()), (approval, control), self.output.getvalue())

    def test_violation(self):
        def port():
            self.service("openiam-durchstich-1-1-postgres-1")
            self.service("openiam-durchstich-1-1-g2-postgres-1")

        def limits():
            self.service("openiam-durchstich-1-1-postgres-1", (0, 0))

        def surplus():
            self.service("openiam-durchstich-1-1-postgres-1")
            self.service("openiam-durchstich-1-1-weiterer-1")

        def killed():
            self.service("openiam-durchstich-1-1-postgres-1")
            self.rows[0]["State"]["OOMKilled"] = True

        kept = ("rest", "container", "stuck", "populated")
        rows = dict(port=port, limits=limits, surplus=surplus, killed=killed)
        for name, case in dict(port={}, limits={}, surplus={}, killed={}, scope=dict(limits=(600, GIB)),
                               generators=dict(generators=3), generator=dict(generators=1, schema_oom=1),
                               generator_killed=dict(generators=1, generator_killed=True),
                               stuck=dict(term=True, stuck=True), populated=dict(populated=True),
                               before=dict(oom=1, begin=False), during=dict(oom=1), rest=dict(rest=True),
                               container=dict(container="openiam-durchstich-1-1-g2")).items():
            with self.subTest(name=name):
                self.count, self.at_release = 0, None
                shutil.rmtree(self.report, ignore_errors=True)
                self.rows.clear()
                rows.get(name, list)()
                self.proof.write_text("{}")
                self.assertIs(self.run_case(embedded.Violation, **case), TWO)
                self.assertState(False, False)
                # Nach unvollständigem Abbau bleibt der Platz belegt.
                self.assertEqual(self.at_release, None if name in kept else (False, False))
                for slot in self.state.glob("*.json"):
                    slot.unlink()

    def test_failed_case(self):
        self.assertIs(self.run_case(RuntimeError, exit=1), TWO)
        self.assertState(True, True)
        self.assertEqual(self.at_release, (True, True))
        self.assertIs(self.run_case(RuntimeError, exit=1), ONE)
        self.assertState(True, True)
        self.output.truncate(0)
        self.assertIs(self.run_case(), ONE)
        self.assertIn("Profil Kontrolle nach rotem Lauf [(", self.output.getvalue())
        self.assertState(False, False)
        self.assertEqual(self.at_release, (False, False))

    def test_serial_mode_is_control(self):
        self.run_case(RuntimeError, exit=1)
        self.assertIs(self.run_case(mode="serial"), ONE)
        self.assertIn("Profil Kontrolle nach rotem Lauf [(", self.output.getvalue())
        self.assertState(False, False)

    def test_other_digest(self):
        self.run_case(RuntimeError, exit=1)
        self.digest.return_value = "sha256:b"
        self.assertIs(self.run_case(), TWO)
        self.assertState(True, False)

    def test_changed_during_control(self):
        self.run_case(RuntimeError, exit=1)
        self.digest.side_effect = ["sha256:a"]
        self.digest.return_value = "sha256:b"
        self.assertIs(self.run_case(), ONE)
        self.assertState(True, False)

    def test_interrupted_control(self):
        for report in (False, True):
            with self.subTest(report=report):
                self.run_case(RuntimeError, exit=1)
                self.assertIs(self.run_case(SystemExit, term=True, report=report), ONE)
                self.assertState(True, True)
                self.assertIs(self.run_case(), ONE)
                self.assertState(False, False)
                self.proof.write_text("{}")

    def test_second_environment(self):
        self.run_case(RuntimeError, exit=2, events=False)
        self.assertState(True, True)
        self.assertIs(self.run_case(RuntimeError, exit=1), ONE)

    def test_without_effect(self):
        for name, error, case in (("before", RuntimeError, dict(exit=2, begin=False)),
                                  ("term", SystemExit, dict(term=True)),
                                  ("serial", RuntimeError, dict(exit=1, mode="serial")),
                                  ("violation", embedded.Violation, dict(oom=1, mode="serial"))):
            with self.subTest(name=name):
                self.assertIs(self.run_case(error, **case), ONE if case.get("mode") == "serial" else TWO)
                self.assertState(True, False)

    def test_end_while_waiting(self):
        self.sleep.side_effect = lambda _: os.kill(os.getpid(), signal.SIGTERM)
        slot = self.state / "anderer.json"
        for reason in ("Speicher", "Platz"):
            for mode in ("auto", "abort"):
                with self.subTest(reason=reason, mode=mode):
                    self.capacity.return_value = (200, 32 * GIB, (3 if reason == "Speicher" else 30) * GIB)
                    if reason == "Platz":
                        slot.write_text(json.dumps(dict(owner=embedded.owner(os.getpid()), limits=[1, 1])))
                    with self.assertRaises(SystemExit):
                        embedded.execute(mode, False)
                    self.assertState(True, False)
                    self.assertEqual(self.runs, [])
                    slot.unlink(missing_ok=True)

    def test_waiting_reason(self):
        slot, queue = self.state / "anderer.json", self.state / "abschluss.waiting"
        identity = json.dumps(embedded.owner(os.getpid()))

        def memory(gib):
            self.capacity.return_value = (200, 32 * GIB, gib * GIB)

        def busy():
            slot.write_text(json.dumps(dict(owner=json.loads(identity), limits=[1, 1])))

        def pending():
            memory(30)
            slot.unlink()
            queue.write_text(identity)

        memory(3)
        steps = iter([lambda: memory(4), busy, lambda: None, pending, lambda: None, queue.unlink])
        self.sleep.side_effect = lambda _: next(steps)()
        self.assertIs(embedded.book("lauf", "auto", False), TWO)
        lines = [line for line in self.output.getvalue().splitlines() if line.startswith("WARTEN")]
        self.assertEqual(lines, [
            f"WARTEN: zu wenig Speicher, Bedarf {5760 * MIB} Bytes, Bestand nach Reserve {GIB} Bytes",
            "WARTEN: belegter Platz anderer", "WARTEN: vorrangiger Abschluss"])

    def test_abort_in_qualification(self):
        for failing in ("abort", "trial", "serial", None):
            with self.subTest(failing=failing):
                self.proof.write_text("{}")

                def monitor(proc, unit, parts, previous, mode, begun):
                    self.cgroup(unit + ".scope", parts[0], int(mode == failing))
                    embedded.sample(self.state / (unit + ".scope"), parts[0])
                    proc.wait()
                    return dict(metadata=embedded.metadata() | dict(commit="c", sauber="ja"))

                self.case = {}
                expected = self.assertRaises(embedded.Violation) if failing else contextlib.nullcontext()
                with patch.object(embedded, "monitor", side_effect=monitor), patch.object(embedded, "publish"), \
                        patch.object(embedded, "profile", return_value={}), \
                        patch.object(embedded, "clean", return_value=True), \
                        patch.object(embedded, "ROOT", self.state), \
                        patch.object(embedded, "call", return_value="c"), \
                        patch.object(embedded, "resources", return_value=set()), expected:
                    (self.state / "build").mkdir(exist_ok=True)
                    embedded.qualify()
                self.assertEqual(self.proof.exists(), failing is None)


if __name__ == "__main__":
    unittest.main()
