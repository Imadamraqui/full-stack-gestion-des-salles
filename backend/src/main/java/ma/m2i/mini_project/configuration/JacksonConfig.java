//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.databind.SerializationFeature;
//import com.fasterxml.jackson.datatype.hibernate5.Hibernate5Module;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//public class JacksonConfig {
//
//    @Bean
//    public ObjectMapper objectMapper() {
//        ObjectMapper mapper = new ObjectMapper();
//        mapper.registerModule(new Hibernate5Module()); // Gestion des proxys Hibernate
//        mapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS); // Éviter les erreurs de proxys
//        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS); // Dates lisibles
//        return mapper;
//    }
//}
