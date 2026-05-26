package com.gamehub.store.config;

import com.gamehub.store.model.*;
import com.gamehub.store.repository.CategoriaRepository;
import com.gamehub.store.repository.MenuOpcionRepository;
import com.gamehub.store.repository.UsuarioRepository;
import com.gamehub.store.repository.VideojuegoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final VideojuegoRepository videojuegoRepository;
    private final MenuOpcionRepository menuOpcionRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DataInitializer(UsuarioRepository usuarioRepository,
                           CategoriaRepository categoriaRepository,
                           VideojuegoRepository videojuegoRepository,
                           MenuOpcionRepository menuOpcionRepository,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.videojuegoRepository = videojuegoRepository;
        this.menuOpcionRepository = menuOpcionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        crearUsuarios();
        crearCatalogo();
        crearMenu();
    }

    private void crearUsuarios() {
        if (!usuarioRepository.existsByEmail("admin@tienda.com")) {
            Usuario admin = new Usuario();
            admin.setNombre("Administrador");
            admin.setEmail("admin@tienda.com");
            admin.setPassword(passwordEncoder.encode("Admin2024!"));
            admin.setRol(Rol.ADMIN);
            usuarioRepository.save(admin);
            log.info("ADMIN creado: admin@tienda.com");
        }
        if (!usuarioRepository.existsByEmail("user@tienda.com")) {
            Usuario user = new Usuario();
            user.setNombre("Usuario Demo");
            user.setEmail("user@tienda.com");
            user.setPassword(passwordEncoder.encode("User2024!"));
            user.setRol(Rol.USER);
            usuarioRepository.save(user);
            log.info("USER creado: user@tienda.com");
        }
    }

    private void crearCatalogo() {
        if (categoriaRepository.count() == 0) {
            Categoria accion = saveCategoria("Acción",    "Juegos de acción y aventura");
            Categoria rpg    = saveCategoria("RPG",       "Juegos de rol");
            Categoria dep    = saveCategoria("Deportes",  "Simuladores deportivos");
            saveCategoria("Estrategia","Juegos de estrategia");

            crearVj("God of War Ragnarok",         "Continúa la saga nórdica",                new BigDecimal("59.99"), 50,  Plataforma.PS5,    Genero.ACCION,   accion, LocalDate.of(2022, 11, 9));
            crearVj("Elden Ring",                  "RPG de mundo abierto de FromSoftware",     new BigDecimal("49.99"), 30,  Plataforma.PC,     Genero.RPG,      rpg,    LocalDate.of(2022,  2, 25));
            crearVj("FIFA 24",                     "La simulación de fútbol más popular",       new BigDecimal("39.99"), 100, Plataforma.PS5,    Genero.DEPORTES, dep,    LocalDate.of(2023,  9, 29));
            crearVj("Halo Infinite",               "Master Chief regresa",                      new BigDecimal("34.99"), 40,  Plataforma.XBOX,   Genero.ACCION,   accion, LocalDate.of(2021, 12, 8));
            crearVj("Zelda: Tears of the Kingdom", "Explora Hyrule desde los cielos",           new BigDecimal("69.99"), 25,  Plataforma.SWITCH, Genero.RPG,      rpg,    LocalDate.of(2023,  5, 12));

            log.info("Catálogo inicial cargado: {} videojuegos", videojuegoRepository.count());
        }

        // Ensure Estrategia category exists even if DB was seeded before this change
        if (categoriaRepository.findByNombre("Estrategia").isEmpty()) {
            saveCategoria("Estrategia", "Juegos de estrategia");
            log.info("Categoría Estrategia creada.");
        }
    }

    private void crearMenu() {
        // Always delete and recreate so stale admin items are cleaned up
        var all = menuOpcionRepository.findAll();
        menuOpcionRepository.deleteAll(all.stream().filter(m -> m.getPadre() != null).toList());
        menuOpcionRepository.deleteAll(menuOpcionRepository.findAll());

        // Videojuegos
        MenuOpcion videojuegos = saveMenu("Videojuegos", "🎮", null, null, 1);
        saveMenu("Ver Catálogo", "🏪", "/tienda",      videojuegos, 1);
        saveMenu("Carrito",      "🛒", "/carrito",     videojuegos, 2);
        saveMenu("Mis Pedidos",  "📦", "/mis-pedidos", videojuegos, 3);
        saveMenu("Perfil",       "👤", "/perfil",      videojuegos, 4);

        // Categorías (géneros disponibles)
        MenuOpcion categorias = saveMenu("Categorías", "📂", null, null, 2);
        saveMenu("Acción",    "⚔️", "/tienda?genero=ACCION",    categorias, 1);
        saveMenu("RPG",       "🧙", "/tienda?genero=RPG",       categorias, 2);
        saveMenu("Deportes",  "⚽", "/tienda?genero=DEPORTES",  categorias, 3);
        saveMenu("Estrategia","🗺️", "/tienda?genero=ESTRATEGIA",categorias, 4);

        log.info("Menú cargado: {} opciones", menuOpcionRepository.count());
    }

    private MenuOpcion saveMenu(String nombre, String icono, String ruta, MenuOpcion padre, int orden) {
        MenuOpcion m = new MenuOpcion();
        m.setNombre(nombre);
        m.setIcono(icono);
        m.setRuta(ruta);
        m.setPadre(padre);
        m.setOrden(orden);
        return menuOpcionRepository.save(m);
    }

    private Categoria saveCategoria(String nombre, String desc) {
        Categoria c = new Categoria();
        c.setNombre(nombre);
        c.setDescripcion(desc);
        return categoriaRepository.save(c);
    }

    private void crearVj(String titulo, String desc, BigDecimal precio, int stock,
                          Plataforma plataforma, Genero genero, Categoria cat, LocalDate fecha) {
        Videojuego vj = new Videojuego();
        vj.setTitulo(titulo);
        vj.setDescripcion(desc);
        vj.setPrecio(precio);
        vj.setStock(stock);
        vj.setPlataforma(plataforma);
        vj.setGenero(genero);
        vj.setCategoria(cat);
        vj.setFechaLanzamiento(fecha);
        videojuegoRepository.save(vj);
    }
}
