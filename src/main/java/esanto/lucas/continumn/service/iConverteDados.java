package esanto.lucas.continumn.service;

public interface iConverteDados {
   <T> T obterDados(String json, Class<T> classe);
}
