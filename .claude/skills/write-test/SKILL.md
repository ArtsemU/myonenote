---
name: write-test
description: Write or extend JUnit 5 tests in this project. Use whenever a task adds or changes a rule or a use case, asks to cover something with tests, or fixes a bug, even if the word "test" is not in the task.
---

# Write a test

The "Tests" section of `CLAUDE.md` applies. This skill adds the steps.

1. **Find the rule** in the task or in `docs/mvp-spec.md`. Write down its use case number.
   If the rule is in neither, stop and ask. Do not take it from the code.
2. **Open the test class** of the class under test: same package, `<Class>Test`. Reuse its fields and helpers.
3. **List the cases** for the rule, then write one test for each:
   - normal: the result, and that everything else is kept (id, date, order, neighbors);
   - refused: the exception type and the exact message; for config errors, that the message has the file and the key;
   - boundaries: the last allowed value and the first refused one, built from a constant (`MAX`, `MAX + 1`);
   - after a refusal: the whole state equals the state before it;
   - text input: null, `""`, blank, and spaces around a valid value; id input: null, `""`, unknown.
4. **Write** in the style below.
5. **Prove** it, see the last section.

## Style

- Name: `uc3_whatHappensInWhichCase`. No prefix if the rule has no use case. A refusal of an operation ends with
  `IsRefusedWithReasonAndChangesNothing`.
- Three blocks separated by empty lines: prepare, one action, check. No comments that name the blocks.
- Package-private class and methods, static imports of assertions, expected value first.
- Compare whole objects and lists, not single fields.
- Same check for several values: `@ParameterizedTest` with `@ValueSource`, `@NullSource` or `@CsvSource`.
- Time comes from a test `Clock`, files go to a `@TempDir`. No mocks, no `sleep`.

```java
@Test
void uc3_tooLongNewNameIsRefusedWithReasonAndChangesNothing() {
    Section section = service.createSection("Work");

    var refusal = assertThrows(OperationRefusedException.class,
            () -> service.renameSection(section.id(), "a".repeat(MAX_NAME_LENGTH + 1)));

    assertEquals("Section name must be at most 20 characters", refusal.getMessage());
    assertEquals(List.of(section), service.sections());
}
```

## Proof

1. Copy the project to a temporary folder outside the repository. In the copy, remove the check or logic of the rule.
2. Run `mvn clean verify` in the copy. The new test must fail on its assertion, not on compilation.
   If it passes, fix the test. Repeat for each new rule, one at a time.
3. Run the build in the project. Report both results.
