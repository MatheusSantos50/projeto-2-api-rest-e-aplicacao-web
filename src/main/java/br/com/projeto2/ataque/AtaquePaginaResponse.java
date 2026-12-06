package br.com.projeto2.ataque;

import org.springframework.data.domain.Page;

import java.util.List;

public record AtaquePaginaResponse<T>(List<T> content, MetadadosPagina page) {

    public static <T> AtaquePaginaResponse<T> from(Page<T> resultados) {
        return new AtaquePaginaResponse<>(
                resultados.getContent(),
                new MetadadosPagina(
                        resultados.getSize(),
                        resultados.getTotalElements(),
                        resultados.getTotalPages(),
                        resultados.getNumber()));
    }

    public record MetadadosPagina(int size, long totalElements, int totalPages, int number) {
    }
}
