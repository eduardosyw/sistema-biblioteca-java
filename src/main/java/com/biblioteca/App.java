package com.biblioteca;

import com.biblioteca.config.Config;
import com.biblioteca.controller.ApiController;
import com.biblioteca.repository.Database;
import com.biblioteca.repository.EmprestimoRepositoryJdbc;
import com.biblioteca.repository.LivroRepositoryJdbc;
import com.biblioteca.repository.MultaRepositoryJdbc;
import com.biblioteca.repository.UsuarioRepositoryJdbc;
import com.biblioteca.service.EmprestimoService;
import com.biblioteca.service.LivroService;
import com.biblioteca.service.MultaService;
import com.biblioteca.service.UsuarioService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.javalin.Javalin;
import io.javalin.json.JavalinJackson;

import java.time.Clock;

/** Ponto de entrada: monta as camadas (repository -> service -> controller) e sobe o servidor. */
public class App {

    public static void main(String[] args) {
        Config config = Config.doAmbiente();
        Database db = new Database(config);

        // Repositórios (acesso ao banco)
        var livroRepo = new LivroRepositoryJdbc(db);
        var usuarioRepo = new UsuarioRepositoryJdbc(db);
        var emprestimoRepo = new EmprestimoRepositoryJdbc(db);
        var multaRepo = new MultaRepositoryJdbc(db);

        // Services (regras de negócio)
        var livroService = new LivroService(livroRepo);
        var usuarioService = new UsuarioService(usuarioRepo);
        var emprestimoService = new EmprestimoService(
                usuarioRepo, livroRepo, emprestimoRepo, multaRepo, db, Clock.systemDefaultZone());
        var multaService = new MultaService(multaRepo);

        // JSON com datas legíveis ("2026-12-11" em vez de números)
        ObjectMapper mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        Javalin app = Javalin.create(cfg -> {
            cfg.jsonMapper(new JavalinJackson(mapper, false));
            cfg.staticFiles.add("/public"); // front-end em src/main/resources/public
        });

        new ApiController(livroService, usuarioService, emprestimoService, multaService)
                .registrarRotas(app);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            app.stop();
            db.close();
        }));

        app.start(config.porta());
        System.out.println("Biblioteca no ar: http://localhost:" + config.porta());
    }
}
