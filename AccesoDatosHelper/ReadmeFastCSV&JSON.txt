
EquipoService gestiona equipos: crear uno, contar por categoría, buscar disponibles por categoría y buscar por texto. No exporta a CSV ni a JSON.
•
CompraService exporta las compras en ambos formatos mediante exportarBaseDeDatos(...): envía objetos Compra a JSON y los convierte a ComprasCsvDto para el CSV.
•
CompraTransferService permite exportar e importar cada formato por separado: exportarAJson(...) / importarDesdeJson(...) y exportarACsv(...) / importarDesdeCsv(...).
•
JsonGenerico implementa la lectura y escritura genérica de JSON.
•
CsvGenerico implementa la lectura y escritura genérica de CSV, con encabezados y separador configurable.
En resumen: JSON lo manejan JsonGenerico y CompraTransferService; CSV, CsvGenerico y CompraTransferService. CompraService utiliza ambos para exportar a la vez.
EquipoRepository está ligado explícitamente a Equipo: implementa Repository<Equipo, Long> y usa Hibernate para buscar, guardar, borrar y hacer consultas por categoría o nombre.
•
CompraRepository trabaja directamente con Compra y usa SessionFactory para leer y guardar compras.
•
HibernateRepository<T, ID> es genérico: recibe la clase de entidad, por ejemplo Equipo.class o Compra.class, y ofrece operaciones comunes como buscar y guardar.
•
Equipo y Compra están marcadas con @Entity, así que Hibernate las reconoce como entidades. Compra además referencia a Equipo con @ManyToOne.
La conexión se centraliza en SessionFactoryProvider, que obtiene el SessionFactory de la configuración de Hibernate. Después, Main se lo pasa a los repositorios. En resumen: models define qué datos representan las entidades; repositories usa Hibernate para operar sobre ellas en la base de datos.