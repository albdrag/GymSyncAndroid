# GymSync - Tu Compañero de Gimnasio

## Datos del Estudiante
- **Estudiante**: Jordan Alban Alvarez Vega
- **Curso**: Desarrollo de Aplicaciones Móviles

---

## Descripción del Proyecto

En este proyecto he desarrollado **GymSync**, una aplicación móvil nativa en Android construida en Kotlin para la gestión personal de entrenamiento de gimnasio, seguimiento de progreso físico y consulta de sucursales cercanas.

La aplicación sigue los principios de arquitectura limpia (Clean Architecture) con el patrón MVVM (Model-View-ViewModel), utilizando componentes de Material Design 3 y manteniendo todo el código fuente escrito en inglés.

---

## Arquitectura y Estructura del Código

El proyecto está organizado en las siguientes capas:

```text
com.example.gymsync/
├── data/
│   └── memory/
│       └── MemoryDataRepository.kt   # Carga y gestiona datos desde JSON en memoria (Singleton)
├── domain/
│   ├── model/                        # Modelos de datos del dominio
│   │   ├── Exercise.kt
│   │   ├── GymBranch.kt
│   │   ├── MuscleGroup.kt
│   │   ├── ProgressPhoto.kt
│   │   ├── Routine.kt
│   │   └── UserProfile.kt
│   └── repository/
│       └── GymSyncRepository.kt      # Interfaz que define las operaciones de datos
├── presentation/
│   ├── activity/                     # Pantallas y vistas de la aplicación
│   │   ├── AddEditExerciseActivity.kt
│   │   ├── DashboardActivity.kt
│   │   ├── ExerciseListActivity.kt
│   │   ├── GymMapActivity.kt
│   │   ├── LoginActivity.kt
│   │   ├── ProgressGalleryActivity.kt
│   │   ├── RoutineListActivity.kt
│   │   └── UserProfileActivity.kt
│   ├── adapter/                      # Adaptadores para RecyclerViews
│   │   ├── ExerciseAdapter.kt
│   │   ├── GymBranchAdapter.kt
│   │   ├── ProgressPhotoAdapter.kt
│   │   └── RoutineAdapter.kt
│   └── viewmodel/                    # Gestión de estado para la UI
│       ├── DashboardViewModel.kt
│       ├── ExerciseViewModel.kt
│       ├── GymMapViewModel.kt
│       ├── ProgressGalleryViewModel.kt
│       └── RoutineViewModel.kt
└── util/                             # Clases de utilidad y validaciones
    ├── DateUtils.kt
    ├── UiState.kt
    └── ValidationUtils.kt
```

---

## Funcionalidades y Cambios Recientes Implementados

1. **Autenticación e Integración de Correo**:
   Implementé la pantalla de inicio de sesión (`LoginActivity`), la cual valida las credenciales del usuario y traslada automáticamente el correo ingresado hacia el perfil activo del sistema.

2. **Perfil de Usuario y Seguimiento Diario**:
   Desarrollé la pantalla `UserProfileActivity` accesible desde el botón de avatar en el Dashboard. Muestra el correo real del inicio de sesión y permite ingresar teléfono, edad, peso en kilogramos, altura en centímetros y marcar el estado del entrenamiento del día (completado o pendiente), actualizando dinámicamente la racha de días entrenados.

3. **Biblioteca de Ejercicios e Instrucciones Detalladas**:
   Implementé la consulta de ejercicios mediante un catálogo limpio. Al presionar sobre cualquier ejercicio se abre una ventana informativa con el diagrama vectorial del grupo muscular trabajado, series, repeticiones, peso y la guía explicativa paso a paso sobre cómo realizar el movimiento.

4. **Búsqueda y Filtros en Tiempo Real**:
   Incorporé una barra de búsqueda dinámica que filtra ejercicios por nombre o descripción a medida que el usuario escribe, junto con etiquetas horizontales (Chips) para filtrar por grupo muscular (Pecho, Piernas, Espalda, Abdomen, Brazos, Hombros, Cardio, Todos).

5. **Rutinas Personalizadas Organizadas por Día**:
   Diseñé el módulo de rutinas clasificadas por días de la semana (Día 1 - Lunes, Día 2 - Martes, etc.). Al crear o editar una rutina se dispone de un menú desplegable (Spinner) para seleccionar el día y un selector múltiple con casillas de verificación (Checkboxes) para vincular los ejercicios deseados de la biblioteca. Además, al tocar cualquier ejercicio dentro de una rutina se despliega su guía técnica completa.

6. **Cuadros de Diálogo de Confirmación**:
   Apliqué cuadros de diálogo emergentes mediante `MaterialAlertDialogBuilder` para solicitar confirmación previa del usuario antes de guardar o eliminar cualquier registro en la aplicación (ejercicios, rutinas, fotos de progreso o sucursales).

7. **Galería de Progreso y Sucursales de Gimnasios**:
   Incluí el registro de fotos de progreso físico con fecha, peso e impresiones, así como la consulta de sucursales del gimnasio con su estado de apertura, horario, dirección y distancia, permitiendo además agregar nuevas sucursales mediante un formulario interactivo.

8. **Persistencia mediante JSON y Patrón Singleton**:
   Los datos del sistema se inicializan a partir del archivo `app/src/main/assets/gymsync_data.json` y son gestionados en memoria mediante `MemoryDataRepository` implementado como Singleton, garantizando consistencia de datos entre todas las actividades.

9. **Soporte Multi-Idioma**:
   Todo el código fuente está escrito en inglés y los recursos de texto cuentan con traducción completa entre inglés (`strings.xml`) y español (`values-es/strings.xml`).

---

## Video de Demostración

Enlace a la demostración en video del funcionamiento de la aplicación:
https://www.youtube.com/watch?v=4sS3u-oV_aQ

---

## Instrucciones de Configuración y Ejecución

1. Clonar el repositorio desde GitHub:
   ```bash
   git clone https://github.com/albdrag/GymSyncAndroid.git
   ```
2. Abrir el proyecto en Android Studio.
3. Sincronizar el proyecto con Gradle (`Sync Project with Gradle Files`).
4. Seleccionar un emulador o dispositivo Android conectado.
5. Hacer clic en **Run** (`Shift + F10`) para iniciar la aplicación.
