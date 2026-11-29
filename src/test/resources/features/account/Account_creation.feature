Feature: As a bank customer I want to open a financial account So that it is linked to my profile

  @account
  Scenario: Successful financial account creation for a validated customer
    Given I am a customer with a validated identity in the system
    And I have not reached the allowed account limit
    When I request to open a new financial account
    Then the system creates the account successfully with an active status
    And it assigns a unique account number linked to my profile as the owner
    And the initial balance is set to zero

  # Manual: el registro siempre deja al cliente activo y la API no permite dejarlo
  # pendiente de validación; ese estado solo se puede crear en la base de datos.
  @account @manual
  Scenario: Creation rejected because the customer has not completed registration
    Given I am a customer without a validated identity
    When I request to open a new financial account
    Then the system rejects the creation request
    And I am told that I must complete the customer validation process before I can use any service

  @account
  Scenario: Creation rejected for exceeding the maximum number of accounts allowed
    Given I am a customer with a validated identity in the system
    And I already have the maximum number of active accounts allowed
    When I request to open a new financial account
    Then the system rejects the creation request
    And I am told that I have reached the maximum number of active accounts linked to a profile

  @account
  Scenario: Creation rejected because the customer profile is blocked
    Given I am a customer with a validated identity
    And my profile is blocked
    When I request to open a new financial account
    Then the system rejects the creation request
    And I am told that my profile is blocked

  # Manual: el número de cuenta se genera al azar con reintentos; la falla del motor (503)
  # no se puede forzar desde fuera del backend.
  @account @manual
  Scenario: Creation rejected because of an error in the account generation engine
    Given I am a customer with a validated identity
    And I have not reached the allowed account limit
    When I request to open a new financial account
    Then the account is not created on my profile
    And I am told that there is a temporary technical problem and that I should try again later
