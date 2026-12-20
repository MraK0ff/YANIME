import unittest
from validate_git_history import validate_title

class CommitTitleTests(unittest.TestCase):
    def test_accepts_project_title(self):
        self.assertEqual(validate_title("[FEATURE] Расписание: добавить фильтр библиотеки","test"),[])
    def test_accepts_internal_commit(self):
        self.assertEqual(validate_title("[INTERNAL] Хранилище: убрать дублирование настроек","test"),[])
    def test_rejects_english_description(self):
        self.assertTrue(validate_title("[DOCS] Update agent guidance","test"))
    def test_rejects_conventional_commits(self):
        self.assertTrue(validate_title("docs: update agent guidance","test"))
    def test_rejects_unknown_tag(self):
        self.assertTrue(validate_title("[FIX] Исправить отображение рейтинга","test"))
    def test_rejects_vague_description(self):
        self.assertTrue(validate_title("[CI] Update","test"))
    def test_rejects_trailing_period(self):
        self.assertTrue(validate_title("[DOCS] Обновить правила разработки.","test"))
    def test_rejects_lowercase_description(self):
        self.assertTrue(validate_title("[UI] исправить фокус","test"))
    def test_rejects_overlong_title(self):
        self.assertTrue(validate_title("[DOCS] "+"Очень длинное описание "*6,"test"))

if __name__=="__main__": unittest.main()
