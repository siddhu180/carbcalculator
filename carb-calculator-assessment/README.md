# Carbohydrate Calculator: QA Technical Assessment

Test strategy, test cases and a small automation sample for
https://www.calculator.net/carbohydrate-calculator.html

## What is here

| Path | What it is |
|---|---|
| `docs/Carb_Calculator_Test_Document.xlsx` | Test strategy, 31 test cases, and the automation notes (three tabs) |
| `src/test/java/tests/CarbCalculatorTest.java` | Selenium (Java) + TestNG tests for three scenarios |
| `src/test/resources/features/CarbCalculator.feature` | The same three scenarios as Cucumber outlines |

## Automated scenarios

1. Standard profile gives the sample result (TC-01)
2. Age 17, 81 and blank are rejected (TC-06, TC-07, TC-08)
3. Goal calories are 500 / 1,000 from maintenance (TC-22)

## Running the tests

Needs Java 17, Maven and Chrome.

```
mvn test
```

## Things to know

- I have not run these tests against the live page yet. The field locators
  (`cage`, `cheightfeet`, `cheightinch`, `cpound`, `cactivity`, `csex`) come from the
  form's URL parameters, so check them in browser dev tools if a test cannot find a field.
- The feature file is outlines only. There are no step definitions, so it will not run
  until they are added. The TestNG class is the runnable version.
- The 2,133 calories and 227 g for the sample profile are what the site itself shows.
  I checked the calories against the Mifflin-St Jeor formula. Expected values for male,
  Katch-McArdle and the low-calorie profile come from the formula only and need checking.
- Open questions for the product owner are listed in the strategy sheet.

Author: Siddhartha Maruboina
