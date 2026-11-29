Feature: As a bank customer I want to deposit money into an account So that the balance is updated

  @deposit
  Scenario: Successful deposit when handing over the money
    Given I am an identified customer at the bank
    And the account is active
    And the account belongs to the holder
    And the account has a balance
    When I request to deposit money into that account
    And I am told that it belongs to the holder
    And I hand over the money
    Then the deposit is completed
    And the account balance increases by the deposited amount
    And I receive a deposit receipt for the deposited amount

  @deposit
  Scenario: Deposit stopped because the customer does not hand over the money
    Given I am an identified customer at the bank
    And the account is active
    And the account belongs to the holder
    And the account has a balance
    When I request to deposit money into that account
    And I am told that it belongs to the holder
    And I do not hand over the money
    Then the deposit is not made
    And the account balance remains the same
    And I do not receive a deposit receipt
