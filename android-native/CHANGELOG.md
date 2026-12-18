# Neobanco 1.1.0

- **Ya no se cierra al abrir:** la app Android ahora es la misma web de Neobanco (`frontend/`) empaquetada dentro del
  APK y abierta en un WebView, como Ahorro Familiar y Trophy Truck. Funciona sin internet: los datos se guardan solo en
  este teléfono y cualquier dirección externa se bloquea. Si el motor del WebView se cae por falta de memoria, la app se
  vuelve a abrir en vez de cerrarse.
- **Más ligera:** se quitan las pantallas nativas en Compose y el permiso de internet, que ya no se usan.
