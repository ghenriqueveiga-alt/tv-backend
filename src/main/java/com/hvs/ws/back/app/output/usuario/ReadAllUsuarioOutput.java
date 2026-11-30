package com.hvs.ws.back.app.output.usuario;

import com.hvs.ws.back.domain.entity.usuario.Usuario;
import com.hvs.ws.back.domain.pagination.Pagination;

import java.util.ArrayList;
import java.util.List;

public record ReadAllUsuarioOutput(int currentPage,
                                   long perPage,
                                   long total,
                                   List<ReadUsuarioOutput> usuarios) {

    public static ReadAllUsuarioOutput from(final Pagination<Usuario> aUsuarioPagination) {

        final List<ReadUsuarioOutput> list = new ArrayList<>();

        for (Usuario aUsuario : aUsuarioPagination.aContent()) {
            list.add(ReadUsuarioOutput.from(aUsuario));
        }

        return new ReadAllUsuarioOutput(
                aUsuarioPagination.aPageNumber(),
                aUsuarioPagination.aContent().size(),
                aUsuarioPagination.aTotalElements(),
                list);
    }
}
