# Taller AutoPlus

Aplicación de escritorio JavaFX para gestionar los vehículos de un taller y sus reparaciones.
Los datos viven solo en memoria: al arrancar se cargan datos de ejemplo y los cambios se pierden al cerrar.

## Requisitos
- JDK 17 o superior
- Maven 3.8 o superior

## Cómo ejecutarla
```bash
mvn clean javafx:run
```

## Estructura
```
src/main/java
├── module-info.java
└── com/autoplus
    ├── App.java                      Arranque de la aplicación
    ├── model/                        Vehiculo, Reparacion, TipoVehiculo
    ├── service/TallerService.java    Datos en memoria, validación y totales (singleton)
    ├── controller/                   Un controlador por ventana
    └── util/                         Ventanas, Cabecera, Formato, Validacion
src/main/resources/com/autoplus
├── estilo.css                        Manual de estilo común
├── logo.png / icono.png              Logo «Taller AutoPlus»
└── view/                             principal.fxml, alta.fxml, ficha.fxml
```

## Historias de usuario
| Historia | Ventana |
|---|---|
| H1 Listado de vehículos, H2 Búsqueda, H3 Baja, H4 Resumen | Principal |
| H5 Alta de vehículo | Alta |
| H6 Ficha, H7 Registrar reparación (y H8 totales del vehículo) | Ficha |

## Arquitectura
- **Vista**: FXML + `estilo.css`. La cabecera (logo, título y nombre del alumno) es un único componente, `Cabecera`, reutilizado en las tres ventanas.
- **Controlador**: gestiona eventos y actualiza la interfaz. No guarda datos propios.
- **Servicio**: `TallerService` (singleton) guarda las listas observables, valida los datos y calcula los totales.
- Las tres ventanas comparten la misma instancia del servicio, así los cambios se reflejan al momento.

## Convención de commits
Un commit por historia de usuario con el formato `H3 Baja de vehículo`.
