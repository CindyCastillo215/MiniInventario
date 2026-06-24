package com.ipn.mx.miniinventario.features.producto.controller;

import com.ipn.mx.miniinventario.core.entidades.Producto;
import com.ipn.mx.miniinventario.features.producto.service.ProductoService;
import com.ipn.mx.miniinventario.features.mail.service.EmailService; // Importamos el servicio de correo
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@CrossOrigin(origins = "*")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private EmailService emailService; // Inyectamos el servicio de e-mails para poder usarlo

    @GetMapping
    public ResponseEntity<List<Producto>> getAll() {
        return ResponseEntity.ok(productoService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> getById(@PathVariable Long id) {
        Producto producto = productoService.findById(id);
        if (producto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(producto);
    }

    @PostMapping
    public ResponseEntity<Producto> create(@RequestBody Producto producto) {
        // 1. Guardamos el producto en la base de datos MySQL de forma normal
        Producto nuevoProducto = productoService.save(producto);

        try {
            // 2. Forzamos el envío del correo de notificación
            // CAMBIA "tu_correo@gmail.com" por el correo real donde quieres recibir el mensaje
            emailService.enviarCorreo(
                    "castillosurianocindykaren@gmail.com\n",
                    "¡Alerta de Inventario: Producto Registrado!",
                    "Se ha agregado un nuevo producto al sistema: " + nuevoProducto.getNombreProducto() + " con un precio de $" + nuevoProducto.getPrecioProducto()
            );
        } catch (Exception e) {
            System.out.println("No se pudo enviar el correo, pero el producto sí se guardó.");
            e.printStackTrace();
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoProducto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Producto> update(@PathVariable Long id, @RequestBody Producto producto) {
        Producto productoExistente = productoService.findById(id);
        if (productoExistente == null) {
            return ResponseEntity.notFound().build();
        }
        producto.setIdProducto(id);
        return ResponseEntity.ok(productoService.save(producto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Producto producto = productoService.findById(id);
        if (producto == null) {
            return ResponseEntity.notFound().build();
        }
        productoService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
