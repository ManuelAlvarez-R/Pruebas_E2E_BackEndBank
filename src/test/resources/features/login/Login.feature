Feature: As a bank customer or employee I want to sign in with my username and password So that I can securely access the services that apply to me

  # Case 1: No problems
  @login
  Scenario: Successful sign-in with the correct username and password
    Given I am registered at the bank
    And my status is active
    When I enter my correct username and password
    Then I sign in to the bank
    And I can use the services that apply to me

  # Case 2: Incorrect password
  @login
  Scenario: Sign-in rejected because the password is incorrect
    Given I am registered at the bank
    When I enter my correct username with an incorrect password
    Then access is denied
    And I am told that the username or password is invalid


  # Case 3: sign in failed due to the fact that the user is inactive

  # Manual: solo un usuario con rol ADMINISTRADOR puede inactivar un cliente y no se cuenta con uno.
  # Para automatizarlo: cambiar @manual por @admin y definir ADMIN_USUARIO / ADMIN_CONTRASENA
  # (variables de entorno) con un usuario administrador; el step "my status is inactive" ya está implementado.
  @login @manual
  Scenario: Sign-in rejected because the user is inactive
    Given I am registered at the bank
    And my status is inactive
    When I enter my correct username and password
    Then access is denied
    And I am told that my user is inactive and I must contact the bank


# Case 4: sign in failed due to the fact that the user is blocked

  # Manual: el bloqueo permanente no se puede provocar por la API. El tercer intento fallido
  # deja un bloqueo temporal (ver el último escenario); el permanente solo existe en la base de datos.
  @login @manual
  Scenario: Sign-in rejected because the user is blocked
    Given I am registered at the bank
    And my status is blocked
    When I enter my correct username and password
    Then access is denied
    And I am told that my user is blocked and I must contact the bank

  # Case 5: Lockout after repeated failed attempts
  @login
  Scenario: User temporarily blocked after exceeding the allowed number of attempts
    Given I am registered at the bank
    And I have entered an incorrect username or password consecutively beyond the maximum number of attempts allowed
    When I try to sign in again
    Then my user is temporarily blocked
    And I am told how long I must wait before trying again
