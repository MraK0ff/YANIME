import unittest

from validate_privacy import (
    FORBIDDEN_NAMES,
    PRIVATE_KEY,
    UNIX_HOME,
    WINDOWS_HOME,
    forbidden_name,
)


class PrivacyPolicyTests(unittest.TestCase):
    def test_detects_windows_home_without_real_username_fixture(self):
        separator = chr(92)
        sample = "C:" + separator + "Users" + separator + "developer" + separator + "project"
        self.assertIsNotNone(WINDOWS_HOME.search(sample))

    def test_detects_unix_home(self):
        self.assertIsNotNone(UNIX_HOME.search("/" + "Users" + "/developer/Downloads/file.json"))
        self.assertIsNotNone(UNIX_HOME.search("/" + "home" + "/alex/projects/repo"))
        self.assertIsNone(UNIX_HOME.search("/" + "home" + "/release/618-slug"))

    def test_allows_known_ci_paths(self):
        self.assertIsNone(UNIX_HOME.search("/" + "home" + "/runner/work/project"))
        self.assertIsNone(UNIX_HOME.search("/" + "home" + "/github/work/project"))

    def test_public_certificates_are_not_private_keys(self):
        self.assertIsNone(PRIVATE_KEY.search(b"-----BEGIN " + b"CERTIFICATE-----"))
        self.assertIsNotNone(PRIVATE_KEY.search(b"-----BEGIN " + b"PRIVATE KEY-----"))

    def test_rust_build_output_paths_are_forbidden(self):
        self.assertTrue(forbidden_name("feature/module/rust/library/target/release/library.dll"))

    def test_forbidden_local_config_names_are_covered(self):
        self.assertIn("local.properties", FORBIDDEN_NAMES)
        self.assertIn("secrets.properties", FORBIDDEN_NAMES)


if __name__ == "__main__":
    unittest.main()
