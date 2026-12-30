"""Grenzfälle der Profilwahl ohne Dienste oder künstlichen Speicherdruck."""
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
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


if __name__ == "__main__":
    unittest.main()
