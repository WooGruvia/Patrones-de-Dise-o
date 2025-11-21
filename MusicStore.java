import java.util.ArrayList;
import java.util.List;
class Album{ //Sigue el Principio SRP(Single Responsability Principle)
    private String titulo;
    private String artista;
    private double precio;
    public Album(String titulo, String artista, double precio){
        this.titulo=titulo;
        this.artista=artista;
        this.precio=precio;
    }
    public String getTitulo(){ return titulo; }
    public String getArtista(){ return artista; }
    public double getPrecio(){ return precio;}
}

abstract class Venta{ //Clase abstracta Venta. Se aplica SRP y se prepara para el OCP(Open/Closed Principle)
    protected Album album;
    public Venta(Album album){
        this.album=album;
    }
    public abstract void procesarVenta();
}

class VentaFisica extends Venta{ //VentaFisica es una extensión de Venta. Cumple con OCP y también refleja LSP (Liskov Substitution Principle)
    public VentaFisica(Album album){
        super(album);
    }
    @Override
    public void procesarVenta(){
        System.out.println("Procesando la venta fisica del album: " + album.getTitulo() + " - Total: " + album.getPrecio());
    }
}

abstract class VentaDecorator extends Venta{ //Aplicando el Patron estructural:Decorator. Clase base decorator permite agregar funciones extra a una venta sin modificar VentaFisica
    protected Venta ventaDecorada;
    public VentaDecorator(Venta venta){
        super(venta.album);
        this.ventaDecorada=venta;
    }
}
class VentaPreOrden extends VentaDecorator{ //Agrega la característica de PRE-ORDEN a una venta
    public VentaPreOrden(Venta venta){
        super(venta);
    }
    @Override
    public void procesarVenta(){
        System.out.println("Esta es una venta de un album en PRE-ORDEN.");
        ventaDecorada.procesarVenta();
    }
}

abstract class CreadorVenta{ //Aplicando el Patron Creacional:Factory method. Decide que tipo de venta crear sin que el codigo principal dependa de una clase concreta
    public abstract Venta crearVenta(Album album);
}

class CreadorVentaFisica extends CreadorVenta{ //Creador concreto que devuelve una VentaFisica sin tocar la logica ya existente
    @Override
    public Venta crearVenta(Album album){
        return new VentaFisica(album);
    }
}

interface GeneradorComprobante{ //Cumple ISP(Interface Segregation Principle)...
    //Aplicando el Patron de comportamiento:Strategy. Esta interfaz define la "estrategia" para generar comprobantes, cada implementacion sera distinto
    void generar (Venta venta);
}

class ImprimirComprobante implements GeneradorComprobante{ //Aquí aplicamos SRP. La estrategia: generar un comprobante impreso
    @Override
    public void generar(Venta venta){
        System.out.println("==COMPROBANTE==");
        System.out.println("Album: " + venta.album.getTitulo());
        System.out.println("Artista: " + venta.album.getArtista());
        System.out.println("Precio: " + venta.album.getPrecio());
    }
}
class EnviarComprobanteCorreo implements GeneradorComprobante{ //Estrategia: Enviar comprobante digital por correo. Permite ampliar funcionalidades sin modificar el codigo existente.
    @Override
    public void generar(Venta venta){
        System.out.println("==COMPROBANTE DIGITAL==");
        System.out.println("Album: " + venta.album.getTitulo());
        System.out.println("Artista: " + venta.album.getArtista());
        System.out.println("Precio: " + venta.album.getPrecio());
        System.out.println("Gracias por su Compra!");
    }
}

class Tienda{ //Se cumple SRP, cumple con OCP y también sigue DIP(Dependency Inversion Principle)
    //Usa el Patron Strategy ya que Tienda depende de la abstracción GeneradorComprobante, permitiendo cambiar la forma de generar comprobantes.
    private List<Venta> ventas = new ArrayList<>();
    private GeneradorComprobante generador;
    public Tienda(GeneradorComprobante generador){
        this.generador=generador; //inyeccion de dependencia
    }
    public void registrarVenta(Venta venta){
        ventas.add(venta);
        venta.procesarVenta();
        generador.generar(venta);
    }
}

public class MusicStore{
    public static void main (String[] args){
        CreadorVenta creador = new CreadorVentaFisica();
        Album album = new Album ("SCAPEDREAM", "NCTDREAM", 13.80);
        Venta venta = creador.crearVenta(album);
        venta = new VentaPreOrden(venta);
        //GeneradorComprobante generador= new ImprimirComprobante();
        GeneradorComprobante generador= new EnviarComprobanteCorreo();
        Tienda tienda = new Tienda(generador);
        tienda.registrarVenta(venta);
        }
}