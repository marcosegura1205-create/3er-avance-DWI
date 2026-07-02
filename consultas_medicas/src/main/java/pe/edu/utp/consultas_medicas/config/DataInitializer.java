package pe.edu.utp.consultas_medicas.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import pe.edu.utp.consultas_medicas.model.entity.Rol;
import pe.edu.utp.consultas_medicas.model.entity.Usuario;
import pe.edu.utp.consultas_medicas.repository.UsuarioRepository;

import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UsuarioRepository usuarioRepository) {
        return args -> {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

            if (!usuarioRepository.existsByUsername("admin")) {
                Usuario admin = new Usuario();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("123456"));
                admin.setNombre("Admin");
                admin.setApellido("Sistema");
                admin.setEmail("admin@medconsultas.local");
                admin.setRol(Rol.ADMIN);
                admin.setActivo(true);
                admin.setCreadoEn(LocalDateTime.now());
                usuarioRepository.save(admin);
            }

            if (!usuarioRepository.existsByUsername("recepcion")) {
                Usuario recep = new Usuario();
                recep.setUsername("recepcion");
                recep.setPassword(encoder.encode("123456"));
                recep.setNombre("Recepcion");
                recep.setApellido("Sistema");
                recep.setEmail("recepcion@medconsultas.local");
                recep.setRol(Rol.RECEPCIONISTA);
                recep.setActivo(true);
                recep.setCreadoEn(LocalDateTime.now());
                usuarioRepository.save(recep);
            }
        };
    }
}