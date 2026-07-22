package ec.grupoa.core.springcafeteria.service.impl;

import ec.grupoa.core.springcafeteria.domain.Cliente;
import ec.grupoa.core.springcafeteria.domain.DetallePedido;
import ec.grupoa.core.springcafeteria.domain.Empleado;
import ec.grupoa.core.springcafeteria.domain.Pedido;
import ec.grupoa.core.springcafeteria.domain.Producto;
import ec.grupoa.core.springcafeteria.dto.DetallePedidoRequest;
import ec.grupoa.core.springcafeteria.dto.DetallePedidoResponse;
import ec.grupoa.core.springcafeteria.dto.PedidoRequest;
import ec.grupoa.core.springcafeteria.dto.PedidoResponse;
import ec.grupoa.core.springcafeteria.repository.ClienteRepository;
import ec.grupoa.core.springcafeteria.repository.DetallePedidoRepository;
import ec.grupoa.core.springcafeteria.repository.EmpleadoRepository;
import ec.grupoa.core.springcafeteria.repository.PedidoRepository;
import ec.grupoa.core.springcafeteria.repository.ProductoRepository;
import ec.grupoa.core.springcafeteria.repository.PedidoStreamRepository;
import ec.grupoa.core.springcafeteria.service.PedidoService;
import ec.grupoa.core.springcafeteria.web.advice.InactiveResourceException;
import ec.grupoa.core.springcafeteria.web.advice.NotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final EmpleadoRepository empleadoRepository;
    private final ProductoRepository productoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final PedidoStreamRepository pedidoStreamRepository;

    @Autowired
    public PedidoServiceImpl(PedidoRepository pedidoRepository,
                             ClienteRepository clienteRepository,
                             EmpleadoRepository empleadoRepository,
                             ProductoRepository productoRepository,
                             DetallePedidoRepository detallePedidoRepository,
                             PedidoStreamRepository pedidoStreamRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.empleadoRepository = empleadoRepository;
        this.productoRepository = productoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.pedidoStreamRepository = pedidoStreamRepository;
    }

    @Override
    @Transactional
    public PedidoResponse create(PedidoRequest request) {
        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() -> new NotFoundException("Cliente no encontrado"));
        if (!cliente.getEstado()) {
            throw new InactiveResourceException("El cliente está inactivo");
        }

        Empleado empleado = empleadoRepository.findById(request.getEmpleadoId())
                .orElseThrow(() -> new NotFoundException("Empleado no encontrado"));
        if (!empleado.getEstado()) {
            throw new InactiveResourceException("El empleado está inactivo");
        }

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setEmpleado(empleado);
        pedido.setMetodoPago(request.getMetodoPago());
        pedido.setTotal(BigDecimal.ZERO);

        Pedido saved = pedidoRepository.save(pedido);

        if (request.getDetalles() != null && !request.getDetalles().isEmpty()) {
            BigDecimal totalAcumulado = BigDecimal.ZERO;
            for (DetallePedidoRequest dReq : request.getDetalles()) {
                Producto prod = productoRepository.findById(dReq.getProductoId())
                        .orElseThrow(() -> new NotFoundException("Producto no encontrado: " + dReq.getProductoId()));
                if (!prod.isEstado()) {
                    throw new InactiveResourceException("El producto " + prod.getNombre() + " está inactivo");
                }
                if (prod.getStock() < dReq.getCantidad()) {
                    throw new IllegalArgumentException("Stock insuficiente para el producto: " + prod.getNombre());
                }

                prod.setStock(prod.getStock() - dReq.getCantidad());
                productoRepository.save(prod);

                DetallePedido detalle = new DetallePedido();
                detalle.setPedido(saved);
                detalle.setProducto(prod);
                detalle.setCantidad(dReq.getCantidad());
                BigDecimal precioUnit = BigDecimal.valueOf(prod.getPrecio());
                detalle.setPrecioUnitario(precioUnit);

                detallePedidoRepository.save(detalle);

                BigDecimal subtotal = precioUnit.multiply(BigDecimal.valueOf(dReq.getCantidad()));
                totalAcumulado = totalAcumulado.add(subtotal);
            }
            saved.setTotal(totalAcumulado);
            saved = pedidoRepository.save(saved);
        }

        PedidoResponse response = toResponse(saved);
        pedidoStreamRepository.emitirNuevoPedido(response);
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public PedidoResponse getById(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pedido no encontrado"));
        return toResponse(pedido);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponse> list() {
        return pedidoRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponse> listByClienteId(Long clienteId) {
        return pedidoRepository.findByClienteId(clienteId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponse> listByEmpleadoId(Long empleadoId) {
        return pedidoRepository.findByEmpleadoId(empleadoId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponse> listByEstado(Boolean estado) {
        return pedidoRepository.findByEstado(estado).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public PedidoResponse updateEstado(Long id, Boolean estado) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pedido no encontrado"));
        pedido.setEstado(estado);
        Pedido updated = pedidoRepository.save(pedido);
        PedidoResponse response = toResponse(updated);
        pedidoStreamRepository.emitirCambio(response);
        return response;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pedido no encontrado"));

        List<DetallePedido> detalles = detallePedidoRepository.findByPedidoId(id);
        for (DetallePedido det : detalles) {
            Producto prod = det.getProducto();
            prod.setStock(prod.getStock() + det.getCantidad());
            productoRepository.save(prod);
        }

        pedidoRepository.delete(pedido);

        PedidoResponse response = toResponse(pedido);
        response.setEstado(false);
        pedidoStreamRepository.emitirCambio(response);
    }

    @Override
    @Transactional
    public DetallePedidoResponse addDetalle(Long pedidoId, DetallePedidoRequest request) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new NotFoundException("Pedido no encontrado"));

        Producto producto = productoRepository.findById(request.getProductoId())
                .orElseThrow(() -> new NotFoundException("Producto no encontrado"));

        if (!producto.isEstado()) {
            throw new InactiveResourceException("El producto está inactivo");
        }
        if (producto.getStock() < request.getCantidad()) {
            throw new IllegalArgumentException("Stock insuficiente");
        }

        producto.setStock(producto.getStock() - request.getCantidad());
        productoRepository.save(producto);

        DetallePedido detalle = new DetallePedido();
        detalle.setPedido(pedido);
        detalle.setProducto(producto);
        detalle.setCantidad(request.getCantidad());
        BigDecimal precioUnit = BigDecimal.valueOf(producto.getPrecio());
        detalle.setPrecioUnitario(precioUnit);

        DetallePedido guardado = detallePedidoRepository.save(detalle);

        BigDecimal subtotal = precioUnit.multiply(BigDecimal.valueOf(request.getCantidad()));
        pedido.setTotal(pedido.getTotal().add(subtotal));
        pedidoRepository.save(pedido);

        pedidoStreamRepository.emitirCambio(toResponse(pedido));

        return toDetalleResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DetallePedidoResponse> getDetallesByPedidoId(Long pedidoId) {
        return detallePedidoRepository.findByPedidoId(pedidoId).stream()
                .map(this::toDetalleResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deleteDetalle(Long detalleId) {
        DetallePedido detalle = detallePedidoRepository.findById(detalleId)
                .orElseThrow(() -> new NotFoundException("Detalle no encontrado"));

        Pedido pedido = detalle.getPedido();
        Producto producto = detalle.getProducto();

        producto.setStock(producto.getStock() + detalle.getCantidad());
        productoRepository.save(producto);

        BigDecimal subtotalDetalle = detalle.getPrecioUnitario().multiply(BigDecimal.valueOf(detalle.getCantidad()));
        BigDecimal nuevoTotal = pedido.getTotal().subtract(subtotalDetalle);
        if (nuevoTotal.compareTo(BigDecimal.ZERO) < 0) {
            nuevoTotal = BigDecimal.ZERO;
        }
        pedido.setTotal(nuevoTotal);

        detallePedidoRepository.delete(detalle);
        pedidoRepository.save(pedido);

        pedidoStreamRepository.emitirCambio(toResponse(pedido));
    }

    private PedidoResponse toResponse(Pedido pedido) {
        PedidoResponse response = new PedidoResponse();
        response.setId(pedido.getId());
        response.setFecha(pedido.getFecha());
        response.setTotal(pedido.getTotal());
        response.setMetodoPago(pedido.getMetodoPago());
        response.setClienteId(pedido.getCliente() != null ? pedido.getCliente().getId() : null);
        response.setEmpleadoId(pedido.getEmpleado() != null ? pedido.getEmpleado().getId() : null);
        response.setEstado(pedido.getEstado());
        // Incluir los detalles
        response.setDetalles(detallePedidoRepository.findByPedidoId(pedido.getId()).stream()
                .map(this::toDetalleResponse)
                .toList());
        return response;
    }

    private DetallePedidoResponse toDetalleResponse(DetallePedido detalle) {
        DetallePedidoResponse response = new DetallePedidoResponse();
        response.setId(detalle.getId());
        response.setPedidoId(detalle.getPedido() != null ? detalle.getPedido().getId() : null);
        response.setProductoId(detalle.getProducto() != null ? detalle.getProducto().getId() : null);
        // Incluir el nombre del producto
        response.setProductoNombre(detalle.getProducto() != null ? detalle.getProducto().getNombre() : "N/A");
        response.setCantidad(detalle.getCantidad());
        response.setPrecioUnitario(detalle.getPrecioUnitario());
        BigDecimal subtotal = detalle.getPrecioUnitario().multiply(BigDecimal.valueOf(detalle.getCantidad()));
        response.setSubtotal(subtotal);
        return response;
    }
}