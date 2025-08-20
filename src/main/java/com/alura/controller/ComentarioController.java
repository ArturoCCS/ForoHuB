package com.alura.controller;

import com.alura.model.Comentario;
import com.alura.model.Topico;
import com.alura.model.Usuario;
import com.alura.repository.ComentarioRepository;
import com.alura.repository.TopicoRepository;
import com.alura.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/comentarios")
public class ComentarioController {

    @Autowired
    private ComentarioRepository comentarioRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TopicoRepository topicoRepository;

    @GetMapping
    public Page<Comentario> getAllComentarios(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return comentarioRepository.findAll(pageable);
    }

    @PostMapping
    public ResponseEntity<?> createComentario(@Valid @RequestBody Comentario comentario) {
        if (comentario.getAutor() == null || comentario.getTopico() == null) {
            return ResponseEntity.badRequest().body("Autor y tópico son obligatorios.");
        }
        Usuario autor = usuarioRepository.findById(comentario.getAutor().getId()).orElse(null);
        Topico topico = topicoRepository.findById(comentario.getTopico().getId()).orElse(null);
        if (autor == null || topico == null) {
            return ResponseEntity.badRequest().body("Autor o tópico no existen.");
        }
        comentario.setAutor(autor);
        comentario.setTopico(topico);

        Comentario saved = comentarioRepository.save(comentario);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Comentario> getComentarioById(@PathVariable Long id) {
        return comentarioRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateComentario(@PathVariable Long id, @Valid @RequestBody Comentario comentarioDetails) {
        return comentarioRepository.findById(id)
                .map(comentario -> {
                    comentario.setMensaje(comentarioDetails.getMensaje());
                    comentarioRepository.save(comentario);
                    return ResponseEntity.ok(comentario);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComentario(@PathVariable Long id) {
        if (!comentarioRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        comentarioRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}