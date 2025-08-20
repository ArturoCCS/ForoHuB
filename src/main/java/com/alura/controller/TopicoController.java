package com.alura.controller;

import com.alura.model.Topico;
import com.alura.model.Usuario;
import com.alura.model.Curso;
import com.alura.repository.TopicoRepository;
import com.alura.repository.UsuarioRepository;
import com.alura.repository.CursoRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/topicos")
public class TopicoController {

    @Autowired
    private TopicoRepository topicoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CursoRepository cursoRepository;

    @GetMapping
    public Page<Topico> getAllTopicos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return topicoRepository.findAll(pageable);
    }

    @PostMapping
    public ResponseEntity<?> createTopico(@Valid @RequestBody Topico topico) {
        if (topico.getAutor() == null || topico.getCurso() == null) {
            return ResponseEntity.badRequest().body("Autor y curso son obligatorios.");
        }
        Usuario autor = usuarioRepository.findById(topico.getAutor().getId()).orElse(null);
        Curso curso = cursoRepository.findById(topico.getCurso().getId()).orElse(null);
        if (autor == null || curso == null) {
            return ResponseEntity.badRequest().body("Autor o curso no existen.");
        }
        topico.setAutor(autor);
        topico.setCurso(curso);

        Topico saved = topicoRepository.save(topico);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Topico> getTopicoById(@PathVariable Long id) {
        return topicoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTopico(@PathVariable Long id, @Valid @RequestBody Topico topicoDetails) {
        return topicoRepository.findById(id)
                .map(topico -> {
                    topico.setTitulo(topicoDetails.getTitulo());
                    topico.setMensaje(topicoDetails.getMensaje());
                    topicoRepository.save(topico);
                    return ResponseEntity.ok(topico);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTopico(@PathVariable Long id) {
        if (!topicoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        topicoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}