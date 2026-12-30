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
        self.capacity = self.enterContext(patch.object(embedded, "capacity", return_value=(200, 32 * GIB, 30 * GIB)))
        self.sleep = self.enterContext(patch.object(embedded.time, "sleep", side_effect=AssertionError("Warten")))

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

    def test_remaining_files(self):
        with patch.object(embedded, "scope_of", return_value=self.state / "control.scope"):
            (self.state / "first.work").write_text(str(self.state))
            with self.assertRaisesRegex(RuntimeError, "Arbeitsverzeichnis"):
                embedded.check_cleanup("first", "probe", None)


if __name__ == "__main__":
    unittest.main()
