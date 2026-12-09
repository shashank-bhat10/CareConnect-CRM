package com.careconnect.service;
import com.careconnect.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import javax.sql.DataSource;
@Component @Profile("demo")
public class DemoSeed implements CommandLineRunner {
    private final DataSource dataSource; private final UserRepository users; private final PasswordEncoder encoder; private final String password;
    public DemoSeed(DataSource ds,UserRepository users,PasswordEncoder encoder,@Value("${app.seed-password}") String password) { this.dataSource=ds;this.users=users;this.encoder=encoder;this.password=password; }
    @Override @Transactional public void run(String... args) throws Exception {
        if(users.count()>0) return;
        if(password.length()<12 || password.length()>72) throw new IllegalArgumentException("SEED_PASSWORD must contain 12 to 72 characters for initial demo seed");
        // Use the transaction-bound connection so data and credential activation commit together.
        var connection=org.springframework.jdbc.datasource.DataSourceUtils.getConnection(dataSource);
        ScriptUtils.executeSqlScript(connection,new ClassPathResource("db/demo/seed.sql"));
        String hash=encoder.encode(password);
        users.findAll().forEach(u->{u.passwordHash=hash; users.save(u);});
    }
}
