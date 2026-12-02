# Política de seguridad

## Versiones soportadas

Solo la rama `main` recibe correcciones de seguridad.

## Cómo reportar una vulnerabilidad

No abras un issue público. Usa **Security > Report a vulnerability**
(Private vulnerability reporting) en este repositorio. Responderemos en un
plazo de 5 días hábiles con la evaluación y el plan de corrección.

## Prácticas del repositorio

- `main` protegida: todo cambio entra por Pull Request con revisión y checks verdes.
- Análisis SAST con CodeQL en cada PR y semanalmente.
- Dependabot alerts y security updates activados.
- Secret scanning y push protection activados.
- Ningún secreto en el código: se usan variables de entorno y GitHub Secrets.
