# Tarea · Parking público · Semáforos, synchronized y monitores

PSP · Tema 6 · 2.º A DAM · 2026/2027 · Nombre y apellidos: Jorge Moreno Rivero

## Estado de la tarea

| Nivel | Clase | Qué hay que hacer | Hecho |
|---|---|---|---|
| 1 | `Nivel1SinControl` | Ejecutar y observar (no se cambia el código) | ☑ |
| 2 | `Nivel2Synchronized` | TODO 2a-2c | ☑ |
| 3 | `Nivel3Semaforos` | TODO 3a-3g | ☑ |
| 4 | `Nivel4Monitor` | TODO 4a-4c | ☑ |

## Capturas

**Nivel 2**

![Nivel 2](capturas/nivel2.png)

**Nivel 3**

![Nivel 3](capturas/nivel3.png)

**Nivel 4**

![Nivel 4](capturas/nivel4.png)

## Respuestas a «Para pensar»

### Nivel 1
1. Sin el `dormir(5)` falla bastante menos, pero no deja de fallar: de 10 ejecuciones me salió ERROR en 7, casi siempre en la caja. Aunque alguna vez saliera todo bien, el programa no sería correcto. La carrera sigue ahí, solo que el hueco entre mirar y entrar es tan pequeño que a veces no se cuela nadie.
2. No se arregla nada. `libres--` y `libres = libres - 1` hacen lo mismo: leer el valor, restarle uno y guardarlo. Son tres pasos y otro hilo se puede meter entre ellos igual que antes.

### Nivel 2
3. Al salir de `entrar()` el coche ya no tiene el cerrojo, así que entre que entra y llama a `getLibres()` otro coche puede entrar o salir. Leería un número que no es el suyo, por ejemplo dos coches diciendo que quedan 0 plazas.
4. Falla «La caja cuadra». `salir()` lee el total, espera y escribe la suma, y si dos coches salen a la vez uno pisa el pago del otro. En mi prueba salieron 4 € cuando tenían que ser 6 €. También se pueden descuadrar `libres` y `dentro`.

### Nivel 3
5. Sin el `true` el semáforo no es justo. Con 8 coches casi siempre entran en orden porque llegan separados por 20 ms, pero no está garantizado: cuando se libera una plaza se la puede llevar uno que acaba de llegar. Con muchos coches alguno podría quedarse esperando mucho tiempo o no entrar nunca (inanición).
6. Funciona mientras todo vaya bien. Si salta una excepción entre el `acquire()` y el `release()` (por ejemplo, el hilo se interrumpe esperando el cajero), la plaza no se devuelve y el parking se queda con una plaza menos para siempre. Con tres fallos así se quedaría bloqueado.
7. Con `Semaphore(2)` podrían pagar dos conductores a la vez en un cajero que solo hay uno. Aquí la caja no se descuadraría porque `Caja` es synchronized, pero el semáforo ya no representa la realidad. Con `Semaphore(0)` nadie puede pagar nunca: el primer coche se queda esperando en el cajero, los demás en la barrera, y el programa no termina.

### Nivel 4
8. El que espera plaza sale como `WAIT`, porque está dentro de `wait()` sin tiempo límite. El que está aparcado sale como `TWAIT`, porque está en `Util.dormir()`, que es un sleep con tiempo. No es lo mismo: el primero solo despierta cuando alguien hace `notifyAll()` y el segundo despierta solo cuando pasa el tiempo.
9. Aquí funciona porque todos los que esperan quieren lo mismo (una plaza), así que da igual a quién despierte. En un productor-consumidor con un buffer, en el mismo objeto esperan productores (buffer lleno) y consumidores (buffer vacío). Con `notify()` un productor podría despertar a otro productor en vez de a un consumidor, nadie avanza y el programa se queda colgado.
10. Con `if` me falló en todas las ejecuciones la comprobación «Nunca hubo más coches que plazas» (llegó a 7/3). Pasa esto: C1, C2 y C3 ocupan las 3 plazas y C4 a C8 se quedan en `wait()`. Sale C1, `libres` pasa a 1 y `notifyAll()` despierta a los cinco. C4 coge el cerrojo y entra (libres = 0). Luego lo coge C5, que con `if` no vuelve a comprobar, y entra también (libres = -1), y lo mismo C6, C7 y C8. Con `while` cada uno vuelve a mirar `libres == 0` y se duerme otra vez.
