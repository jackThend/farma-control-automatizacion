import argparse
import os
import shutil
import signal
import subprocess
import sys
import tempfile
import time
from pathlib import Path
from urllib.request import urlopen

# rutas del ambiente de prueba
RAIZ = Path(__file__).resolve().parent.parent
ENTORNO = Path(os.environ.get("FARMACONTROL_ENTORNO", Path(tempfile.gettempdir()) / "farmacontrol-prueba"))
JAR_GENERADO = RAIZ / "target" / "farma-control-automatizacion-0.1.2.jar"
JAR_ACTUAL = ENTORNO / "actual.jar"
JAR_ANTERIOR = ENTORNO / "anterior.jar"
ARCHIVO_PID = ENTORNO / "servidor.pid"
ARCHIVO_REGISTRO = ENTORNO / "servidor.log"
PUERTO = int(os.environ.get("PUERTO_PRUEBA", "8081"))


def detener_servidor():
    if not ARCHIVO_PID.exists():
        return
    pid = int(ARCHIVO_PID.read_text().strip())
    try:
        os.kill(pid, signal.SIGTERM)
        print("Servidor anterior detenido, pid " + str(pid))
        time.sleep(1)
    except OSError:
        print("El proceso anterior ya no estaba activo")
    ARCHIVO_PID.unlink(missing_ok=True)


def iniciar_servidor():
    ENTORNO.mkdir(parents=True, exist_ok=True)
    entorno_ejecucion = os.environ.copy()
    entorno_ejecucion["PORT"] = str(PUERTO)
    with ARCHIVO_REGISTRO.open("w", encoding="utf-8") as registro:
        proceso = subprocess.Popen(
            ["java", "-jar", str(JAR_ACTUAL)],
            env=entorno_ejecucion,
            stdout=registro,
            stderr=subprocess.STDOUT,
        )
    ARCHIVO_PID.write_text(str(proceso.pid), encoding="utf-8")
    print("Servidor iniciado en puerto " + str(PUERTO) + ", pid " + str(proceso.pid))


def comprobar_salud():
    direccion = "http://127.0.0.1:" + str(PUERTO) + "/estado"
    intento = 0
    # se prueba varias veces porque java se demora en levantar
    while intento < 20:
        try:
            with urlopen(direccion, timeout=2) as respuesta:
                datos_temp = respuesta.read().decode("utf-8")
                # print("respuesta estado:", datos_temp)
                if respuesta.status == 200 and '"estado":"ok"' in datos_temp:
                    print("Comprobacion de estado correcta")
                    return True
        except Exception:
            time.sleep(0.5)
        intento += 1
    print("La comprobacion de estado no respondio correctamente")
    return False


def restaurar_version_anterior():
    if not JAR_ANTERIOR.exists():
        print("No existe una version anterior para restaurar")
        return False
    print("Restaurando version anterior")
    detener_servidor()
    shutil.copy2(JAR_ANTERIOR, JAR_ACTUAL)
    iniciar_servidor()
    if comprobar_salud():
        print("ROLLBACK OK, version anterior disponible")
        return True
    print("El rollback no pudo dejar disponible el servicio")
    return False


def desplegar(simular_fallo):
    if not JAR_GENERADO.exists():
        print("No se encontro el JAR, primero ejecuta mvn clean package")
        return 1
    ENTORNO.mkdir(parents=True, exist_ok=True)
    # respaldo del jar actual para el rollback
    if JAR_ACTUAL.exists():
        shutil.copy2(JAR_ACTUAL, JAR_ANTERIOR)
        print("Respaldo de la version actual creado")
    detener_servidor()
    if simular_fallo:
        # se instala un archivo malo para que falle y haga rollback
        JAR_ACTUAL.write_text("archivo invalido para comprobar rollback", encoding="utf-8")
        print("Se instalara un archivo invalido para comprobar el rollback")
    else:
        shutil.copy2(JAR_GENERADO, JAR_ACTUAL)
        print("Nueva version copiada al ambiente de prueba")
    iniciar_servidor()
    if comprobar_salud():
        print("DESPLIEGUE OK en http://127.0.0.1:" + str(PUERTO))
        return 0
    print("Fallo el despliegue, se iniciara el rollback")
    if restaurar_version_anterior():
        return 0 if simular_fallo else 1
    return 1


def main():
    parser = argparse.ArgumentParser(description="Gestiona el ambiente de prueba de FarmaControl")
    subcomandos = parser.add_subparsers(dest="comando", required=True)
    comando_desplegar = subcomandos.add_parser("desplegar")
    comando_desplegar.add_argument("--simular-fallo", action="store_true")
    subcomandos.add_parser("rollback")
    subcomandos.add_parser("detener")
    argumentos = parser.parse_args()

    if argumentos.comando == "desplegar":
        return desplegar(argumentos.simular_fallo)
    if argumentos.comando == "rollback":
        return 0 if restaurar_version_anterior() else 1
    detener_servidor()
    return 0


if __name__ == "__main__":
    sys.exit(main())
