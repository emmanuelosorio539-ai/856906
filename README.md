# Donut Auction Helper (Fabric, MC 26.3, solo cliente)

Panel de subastas para DonutSMP. Abre con `/aucmod`.

Funciones: selector de item (hotbar 1-9), precio, timer local, min/max bid con validacion,
historial de pujas (`/aucmod history`), pujas no apilables (una a la vez con cooldown), lista de subastas con cuenta regresiva,
alertas antes y al terminar, config guardada en `config/donutauction.json`
(comandos `sellCommand` y `bidCommand` editables).

## Compilar
- GitHub: sube el repo -> pestaña Actions -> descarga el artefacto `.jar`.
- Local: `gradle build` (Java 25) -> `build/libs/`.

Si fallan versiones, revisa https://fabricmc.net/develop y ajusta `gradle.properties`.
