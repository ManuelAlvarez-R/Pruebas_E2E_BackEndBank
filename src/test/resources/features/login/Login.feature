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

  # Manual: solo un usuario con rol ADMINISTRADOR puede inactivar un cliente y no se cuenta con uno.
  # Para automatizarlo: quitar @manual y definir ADMIN_USUARIO / ADMIN_CONTRASENA
  # (variables de entorno) con un usuario administrador; el step "my status is inactive" ya está implementado.
  @manual
  Scenario: Sign-in rejected because the user is inactive
    Given I am registered at the bank
    And my status is inactive
    When I enter my correct username and password
    Then access is denied
    And I am told that my user is inactive and I must contact the bank

  # Manual: el bloqueo permanente no se puede provocar por la API. El tercer intento fallido
  # deja un bloqueo temporal (ver el último escenario); el permanente solo existe en la base de datos.
  @manual
  Scenario: Sign-in rejected because the user is blocked
    Given I am registered at the bank
    And my status is blocked
    When I enter my correct username and password
    Then access is denied
    And I am told that my user is blocked and I must contact the bank

  # Case 5: Lockout after repeated failed attempts
  Scenario: User temporarily locked after exceeding the maximum number of allowed attempts
    Given I am registered at the bank
    And I have entered an incorrect username or password consecutively, exceeding the maximum number of allowed attempts
    When I try to sign in again
    Then my user is temporarily locked
    And I am told how long I must wait before trying again
