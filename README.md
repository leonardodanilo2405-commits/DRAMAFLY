# DRAMAFLY / DRAMIFY

Aplicación Android de descubrimiento de dramas asiáticos.

## Funciones
- Inicio cinematográfico y navegación inferior.
- Catálogo inicial y búsqueda por título, país y género.
- Carga de información y portadas desde el catálogo público de TVmaze cuando hay conexión.
- Fichas de dramas, sinopsis, puntuación y favoritos guardados localmente.
- Modo oscuro y perfil.
- Comprobador de actualizaciones que consulta las publicaciones oficiales de GitHub y abre el instalador de Android.

## Compilación
La compilación automática se ejecuta en GitHub Actions con **Construir APK de DRAMIFY**. El artefacto de prueba se llama `DRAMIFY-APK-debug`.

## Actualizaciones instalables
Para publicar APKs que se puedan instalar encima de la versión anterior, configura una firma privada y estable mediante estos GitHub Actions Secrets:
- `ANDROID_KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

Cuando estén configurados, Actions compila un APK firmado y publica la versión `v1.1.0` como GitHub Release. No compartas el archivo de firma ni sus contraseñas en el chat ni los subas al repositorio.


La firma de publicación estable está configurada en GitHub Actions para generar APKs de actualización.
