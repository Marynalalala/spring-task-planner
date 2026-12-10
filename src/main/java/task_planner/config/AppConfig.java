
package task_planner.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import task_planner.service.OperationStamp;
import java.util.Locale;
import java.time.format.DateTimeFormatter;

@Configuration
public class AppConfig {

    @Bean
    public DateTimeFormatter dateFormatter() {
        return DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("uk-UA"));
    }

    @Bean
    @Scope("prototype")
    public OperationStamp operationStamp() {
        return new OperationStamp();
    }
}
