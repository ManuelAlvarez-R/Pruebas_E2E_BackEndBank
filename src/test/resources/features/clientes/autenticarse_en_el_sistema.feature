Feature: Sign in to the system
  As a bank customer or employee
  I want to sign in with my username and password
  So that I can securely access the services that correspond to me

  # Case 1: No problems
  Scenario: Successful sign-in with the correct username and password
    Given I am registered at the bank
    And my status is active
    When I enter my correct username and password
    Then I sign in to the bank
    And I can use the services that correspond to me

  # Case 2: Incorrect password
  Scenario: Sign-in rejected because of an incorrect password
    Given I am registered at the bank
    When I enter my correct username together with an incorrect password
    Then access is denied
    And I am told that the username or the password is invalid

  # Case 5: Lockout after repeated failed attempts
  Scenario: User temporarily locked after exceeding the maximum number of allowed attempts
    Given I am registered at the bank
    And I have entered an incorrect username or password consecutively, exceeding the maximum number of allowed attempts
    When I try to sign in again
    Then my user is temporarily locked
    And I am told how long I must wait before trying again
