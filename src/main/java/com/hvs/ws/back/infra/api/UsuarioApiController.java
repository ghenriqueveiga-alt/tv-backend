package com.hvs.ws.back.infra.api;

import com.hvs.ws.back.app.command.usuario.*;
import com.hvs.ws.back.app.usecase.usuario.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/usuario")
public class UsuarioApiController {

    private final CreateUsuarioUseCase createUsuarioUseCase;
    private final ReadUsuarioUseCase readUsuarioUseCase;
    private final ReadAllUsuarioUseCase readAllUsuarioUseCase;
    private final UpdateUsuarioUseCase updateUsuarioUseCase;
    private final PatchUsuarioUseCase patchUsuarioUseCase;
    private final DeleteUsuarioUseCase deleteUsuarioUseCase;

    public UsuarioApiController(final CreateUsuarioUseCase createUsuarioUseCase,
                                final ReadUsuarioUseCase readUsuarioUseCase,
                                final ReadAllUsuarioUseCase readAllUsuarioUseCase,
                                final UpdateUsuarioUseCase updateUsuarioUseCase,
                                final PatchUsuarioUseCase patchUsuarioUseCase,
                                final DeleteUsuarioUseCase deleteUsuarioUseCase) {

        this.createUsuarioUseCase = createUsuarioUseCase;
        this.readUsuarioUseCase = readUsuarioUseCase;
        this.readAllUsuarioUseCase = readAllUsuarioUseCase;
        this.updateUsuarioUseCase = updateUsuarioUseCase;
        this.patchUsuarioUseCase = patchUsuarioUseCase;
        this.deleteUsuarioUseCase = deleteUsuarioUseCase;
    }

    @PostMapping
    public ResponseEntity<?> createUsuario(@RequestBody CreateUsuarioCommand aInput) {

        return this.createUsuarioUseCase.execute(aInput)
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    @GetMapping(value = "/id/{id}")
    public ResponseEntity<?> readUsuarioById(@PathVariable("id") Long aId) {

        return this.readUsuarioUseCase.execute(ReadUsuarioCommand.from(aId))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    @GetMapping(value = "/uuid/{uuid}")
    public ResponseEntity<?> readUsuarioByUuid(@PathVariable("uuid") String aUuid) {

        return this.readUsuarioUseCase.execute(ReadUsuarioCommand.from(aUuid))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    @GetMapping
    public ResponseEntity<?> readAllUsuario(@RequestParam(required = false) String search,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size,
                                            @RequestParam(defaultValue = "id") String sort,
                                            @RequestParam(defaultValue = "asc") String direction) {

        return this.readAllUsuarioUseCase.execute(new ReadAllUsuarioCommand(
                        new UsuarioSearchQuery(search, page, size, sort, direction)))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    @PutMapping(value = "/id/{id}")
    public ResponseEntity<?> updateUsuarioById(@PathVariable("id") Long aId,
                                               @RequestBody UpdateUsuarioCommand aInput) {

        return this.updateUsuarioUseCase.execute(UpdateUsuarioCommand.from(aId, aInput))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    @PutMapping(value = "/uuid/{uuid}")
    public ResponseEntity<?> updateUsuarioByUuid(
            @PathVariable("uuid") String aUuid,
            @RequestBody UpdateUsuarioCommand aInput) {

        return this.updateUsuarioUseCase.execute(UpdateUsuarioCommand.from(aUuid, aInput))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    @PatchMapping(value = "/id/{id}")
    public ResponseEntity<?> patchUsuarioById(@PathVariable("id") Long aId,
                                              @RequestBody PatchUsuarioCommand aInput) {

        return this.patchUsuarioUseCase.execute(PatchUsuarioCommand.from(aId, aInput))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    @PatchMapping(value = "/uuid/{uuid}")
    public ResponseEntity<?> patchUsuarioByUuid(@PathVariable("uuid") String aUuid,
                                                @RequestBody PatchUsuarioCommand aInput) {

        return this.patchUsuarioUseCase.execute(PatchUsuarioCommand.from(aUuid, aInput))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    @DeleteMapping(value = "/id/{id}")
    public ResponseEntity<?> deleteUsuarioById(@PathVariable("id") Long aId) {

        return this.deleteUsuarioUseCase.execute(DeleteUsuarioCommand.from(aId))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    @DeleteMapping(value = "/uuid/{uuid}")
    public ResponseEntity<?> deleteUsuarioByUuid(@PathVariable("uuid") String aUuid) {

        return this.deleteUsuarioUseCase.execute(DeleteUsuarioCommand.from(aUuid))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }
}
