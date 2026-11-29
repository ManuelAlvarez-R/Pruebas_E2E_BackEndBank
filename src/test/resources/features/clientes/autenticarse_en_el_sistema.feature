# language: es
@HU1.4
Característica: Autenticarse en el sistema
  Como cliente o colaborador del banco
  Quiero ingresar con mi usuario y contraseña
  Para acceder de forma segura a los servicios que me corresponden

  # Caso 1: Sin problemas
  @ingreso_exitoso
  Escenario: Ingreso exitoso con usuario y contraseña correctos
    Dado que estoy registrado en el banco
    Y mi estado es activo
    Cuando ingreso mi usuario y contraseña correctos
    Entonces ingreso al banco
    Y puedo usar los servicios que me corresponden

  # Caso 2: Contraseña incorrecta
  @contrasena_incorrecta
  Escenario: Ingreso rechazado por contraseña incorrecta
    Dado que estoy registrado en el banco
    Cuando ingreso mi usuario correcto junto con una contraseña incorrecta
    Entonces se rechaza el acceso
    Y se me informa que el usuario o la contraseña son inválidos

  # Caso 5: Bloqueo por múltiples intentos fallidos
  @bloqueo_temporal
  Escenario: Usuario bloqueado temporalmente tras exceder el número de intentos permitidos
    Dado que estoy registrado en el banco
    Y he ingresado usuario o contraseña incorrectos de forma consecutiva superando el número máximo de intentos permitidos
    Cuando intento ingresar nuevamente
    Entonces mi usuario queda bloqueado temporalmente
    Y se me informa el tiempo que debo esperar antes de intentar de nuevo