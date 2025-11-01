# Limitaciones de NewsAPI

## Plan Gratuito (Developer)

El plan gratuito de NewsAPI tiene las siguientes limitaciones:

### Países Soportados por Categoría

#### ✅ Soporte Completo (Todas las categorías disponibles):
- **us** - Estados Unidos
- **gb** - Reino Unido
- **ca** - Canadá
- **au** - Australia
- **de** - Alemania
- **fr** - Francia

#### ⚠️ Soporte Limitado (Pocas noticias o categorías no disponibles):
- **ar** - Argentina
- **mx** - México
- **co** - Colombia
- **br** - Brasil

### Categorías Disponibles

- `business` - Negocios
- `entertainment` - Entretenimiento
- `general` - General (política, noticias variadas)
- `health` - Salud
- `science` - Ciencia
- `sports` - Deportes
- `technology` - Tecnología

### Notas Importantes

1. **Idioma**: Cuando se usa el parámetro `country`, NO se debe especificar `language` ya que la API puede devolver 0 resultados
2. **Rate Limits**: 100 requests por día en plan gratuito
3. **Datos Históricos**: Solo 1 mes de antigüedad en plan gratuito
4. **Resultados**: Máximo 100 resultados por request

### Recomendación

Para mejor experiencia en la app Jetnews:
- Usa `country=us` para tener acceso a todas las categorías con mucho contenido
- Para otros países latinoamericanos, la API puede devolver pocos o ningún resultado
- Las noticias siempre serán en el idioma del país seleccionado (inglés para US, español para AR/MX/CO)

### Solución Implementada

La app actualmente:
- **Home**: Muestra noticias de tecnología del país seleccionado
- **Intereses**:
  - **Cultura**: Noticias de entretenimiento
  - **Política**: Noticias generales
  - **Deportes**: Noticias deportivas
- No especifica `language` para evitar resultados vacíos
- Funciona mejor con `country=us` debido a limitaciones del plan gratuito
