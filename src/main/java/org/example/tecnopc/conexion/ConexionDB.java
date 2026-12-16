package org.example.tecnopc.conexion;

import org.example.tecnopc.util.ImagenUtil;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

public class ConexionDB {
    private static final String URL = construirUrl();

    private static String construirUrl() {
        java.nio.file.Path carpeta = java.nio.file.Path.of(System.getProperty("user.home"), ".tecnopc");
        try {
            java.nio.file.Files.createDirectories(carpeta);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo crear la carpeta de datos", e);
        }
        return "jdbc:sqlite:" + carpeta.resolve("tecnopc.db");
    }

    public static Connection conectar() throws SQLException {
        Connection conexion = DriverManager.getConnection(URL);
        try (Statement stmt = conexion.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conexion;
    }

    public static void inicializarBaseDatos() throws SQLException {
        String sqlCliente = """
                CREATE TABLE IF NOT EXISTS cliente (
                    id_cliente INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre     TEXT NOT NULL,
                    correo     TEXT NOT NULL UNIQUE,
                    telefono   TEXT NOT NULL
                );
                """;

        String sqlComponente = """
                CREATE TABLE IF NOT EXISTS componente_pc (
                    id             TEXT PRIMARY KEY,
                    tipo           TEXT NOT NULL CHECK (tipo IN ('PROCESADOR', 'TARJETA_GRAFICA')),
                    marca          TEXT NOT NULL,
                    modelo         TEXT NOT NULL,
                    precio_base    REAL NOT NULL CHECK (precio_base > 0),
                    estado         TEXT NOT NULL CHECK (estado IN ('INGRESADO', 'EN_REVISION', 'DISPONIBLE', 'VENDIDO')),
                    id_cliente     INTEGER NOT NULL,
                    nucleos        INTEGER,
                    frecuencia_ghz REAL,
                    memoria_vram   INTEGER,
                    tipo_memoria   TEXT,
                    imagen         BLOB,
                    FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente)
                );
                """;

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlCliente);
            stmt.execute(sqlComponente);
            agregarColumnaImagenSiFalta(conn);

            try (ResultSet rsClientes = stmt.executeQuery("SELECT COUNT(*) FROM cliente")) {
                if (rsClientes.next() && rsClientes.getInt(1) == 0) {
                    String insertCliente = "INSERT INTO cliente (nombre, correo, telefono) VALUES (?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(insertCliente)) {
                        insertarClienteInicial(ps, "Camila Soto", "camila.soto@correo.cl", "911112222");
                        insertarClienteInicial(ps, "Matías Rojas", "matias.rojas@correo.cl", "933334444");
                        insertarClienteInicial(ps, "Valentina Díaz", "valentina.diaz@correo.cl", "955556666");
                        insertarClienteInicial(ps, "Diego Fuentes", "diego.fuentes@correo.cl", "977778888");
                    }
                }
            }

            try (ResultSet rsComp = stmt.executeQuery("SELECT COUNT(*) FROM componente_pc")) {
                if (rsComp.next() && rsComp.getInt(1) == 0) {
                    String insertComp = """
                            INSERT INTO componente_pc
                            (id, tipo, marca, modelo, precio_base, estado, id_cliente, nucleos, frecuencia_ghz, memoria_vram, tipo_memoria, imagen)
                            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                            """;
                    try (PreparedStatement ps = conn.prepareStatement(insertComp)) {
                        insertarCpuInicial(ps, "CPU-001", "AMD", "Ryzen 5 5600X", 159990, "DISPONIBLE", 1, 6, 3.7);
                        insertarGpuInicial(ps, "GPU-001", "NVIDIA", "GeForce RTX 4060", 329990, "DISPONIBLE", 1, 8, "GDDR6");
                        insertarCpuInicial(ps, "CPU-002", "Intel", "Core i7-13700K", 389990, "DISPONIBLE", 2, 16, 5.4);
                        insertarGpuInicial(ps, "GPU-002", "AMD", "Radeon RX 7800 XT", 519990, "DISPONIBLE", 3, 16, "GDDR6");
                        insertarCpuInicial(ps, "CPU-003", "AMD", "Ryzen 7 7800X3D", 419990, "EN_REVISION", 4, 8, 4.2);
                        insertarGpuInicial(ps, "GPU-003", "NVIDIA", "GeForce RTX 4070 Super", 649990, "INGRESADO", 2, 12, "GDDR6X");
                        insertarCpuInicial(ps, "CPU-004", "Intel", "Core i5-12400F", 129990, "VENDIDO", 3, 6, 2.5);
                    }
                }
            }
        }
    }

    private static void insertarClienteInicial(PreparedStatement ps, String nombre, String correo, String telefono) throws SQLException {
        ps.setString(1, nombre);
        ps.setString(2, correo);
        ps.setString(3, telefono);
        ps.executeUpdate();
    }

    private static void insertarCpuInicial(PreparedStatement ps, String id, String marca, String modelo,
                                           double precioBase, String estado, int idCliente,
                                           int nucleos, double frecuenciaGhz) throws SQLException {
        ps.setString(1, id);
        ps.setString(2, "PROCESADOR");
        ps.setString(3, marca);
        ps.setString(4, modelo);
        ps.setDouble(5, precioBase);
        ps.setString(6, estado);
        ps.setInt(7, idCliente);
        ps.setInt(8, nucleos);
        ps.setDouble(9, frecuenciaGhz);
        ps.setNull(10, Types.INTEGER);
        ps.setNull(11, Types.VARCHAR);
        ps.setBytes(12, imagenPorDefecto("PROCESADOR"));
        ps.executeUpdate();
    }

    private static void insertarGpuInicial(PreparedStatement ps, String id, String marca, String modelo,
                                           double precioBase, String estado, int idCliente,
                                           int vram, String tipoMemoria) throws SQLException {
        ps.setString(1, id);
        ps.setString(2, "TARJETA_GRAFICA");
        ps.setString(3, marca);
        ps.setString(4, modelo);
        ps.setDouble(5, precioBase);
        ps.setString(6, estado);
        ps.setInt(7, idCliente);
        ps.setNull(8, Types.INTEGER);
        ps.setNull(9, Types.REAL);
        ps.setInt(10, vram);
        ps.setString(11, tipoMemoria);
        ps.setBytes(12, imagenPorDefecto("TARJETA_GRAFICA"));
        ps.executeUpdate();
    }

    private static byte[] imagenPorDefecto(String tipo) throws SQLException {
        try {
            return ImagenUtil.imagenPorDefecto(tipo);
        } catch (IOException e) {
            throw new SQLException("No se pudo leer la imagen por defecto: " + e.getMessage(), e);
        }
    }

    private static void agregarColumnaImagenSiFalta(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA table_info(componente_pc)")) {
            while (rs.next()) {
                if ("imagen".equals(rs.getString("name"))) {
                    return;
                }
            }
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("ALTER TABLE componente_pc ADD COLUMN imagen BLOB");
        }
    }
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) {
                    conexion.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
