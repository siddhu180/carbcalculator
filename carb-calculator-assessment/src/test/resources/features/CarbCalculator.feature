Feature: Carbohydrate calculator daily calories and carbs
  As a user I want the calculator to return correct, validated results

  Background:
    Given I open the carbohydrate calculator page with US units

  # TC-01
  Scenario Outline: Daily calories and carbs for a standard profile
    When I enter age "<age>", gender "<gender>", height "<feet>" ft "<inches>" in and weight "<pounds>" lb
    And I select the activity level "<activity>"
    And I click Calculate
    Then the "Weight Maintenance" calories are "<calories>"
    And the 40 percent carbohydrate amount is "<carbs40>" grams

    Examples:
      | age | gender | feet | inches | pounds | activity | calories | carbs40 |
      | 25  | female | 5    | 10     | 160    | Light    | 2133     | 227     |

  # TC-06, TC-07, TC-08
  Scenario Outline: Age outside the allowed range 18-80 is rejected
    When I enter age "<age>", gender "female", height "5" ft "10" in and weight "160" lb
    And I select the activity level "Light"
    And I click Calculate
    Then no results table is shown

    Examples:
      | age |
      | 17  |
      | 81  |
      |     |

  # TC-22
  Scenario: Goal calories are offset from maintenance
    When I calculate the standard profile
    Then "Lose 1 lb/week" calories are maintenance minus 500
    And "Lose 2 lb/week" calories are maintenance minus 1000
    And "Gain 1 lb/week" calories are maintenance plus 500
    And "Gain 2 lb/week" calories are maintenance plus 1000
