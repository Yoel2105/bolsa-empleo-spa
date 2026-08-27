package progra4.proyecto1.logic;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import progra4.proyecto1.data.Admin;
import progra4.proyecto1.data.AdminRepository;
import progra4.proyecto1.data.Empresa;
import progra4.proyecto1.data.EmpresaRepository;
import progra4.proyecto1.data.Oferente;
import progra4.proyecto1.data.OferenteRepository;
import progra4.proyecto1.data.PuestoRepository;
import java.util.List;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;

@Service
public class AdminService {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private OferenteRepository oferenteRepository;

    @Autowired
    private PuestoRepository puestoRepository;

    // BCryptPasswordEncoder inyectado desde SecurityConfig
    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Verifica las credenciales del admin al iniciar sesión.
     * Usa passwordEncoder.matches() para comparar con el hash BCrypt.
     * NOTA: Los admins en BD.sql deben tener la clave hasheada (ver Phase 8).
     * Retorna el admin si las credenciales son correctas, null si no.
     */
    public Admin login(String identificacion, String clave) {
        Admin admin = adminRepository.findByIdentificacion(identificacion);
        if (admin != null && passwordEncoder.matches(clave, admin.getClave())) {
            return admin;
        }
        return null;
    }

    // Trae todas las empresas pendientes de aprobacion
    public List<Empresa> obtenerEmpresasPendientes() {
        return empresaRepository.findByAprobada(false);
    }

    // Aprueba una empresa por su id
    public void aprobarEmpresa(Long id) {
        Empresa empresa = empresaRepository.findById(id).orElse(null);
        if (empresa != null) {
            empresa.setAprobada(true);
            empresaRepository.save(empresa);
        }
    }

    // Trae todos los oferentes pendientes de aprobacion
    public List<Oferente> obtenerOferentesPendientes() {
        return oferenteRepository.findByAprobado(false);
    }

    // Aprueba un oferente por su id
    public void aprobarOferente(Long id) {
        Oferente oferente = oferenteRepository.findById(id).orElse(null);
        if (oferente != null) {
            oferente.setAprobado(true);
            oferenteRepository.save(oferente);
        }
    }

    // Devuelve los datos agrupados por mes para mostrar en la vista
    public List<Object[]> obtenerPuestosPorMes() {
        return puestoRepository.contarPorMes();
    }

    // Genera el PDF y devuelve los bytes
    public byte[] generarReportePDF() {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, baos);
            document.open();

            Font fuenteTitulo = new Font(Font.HELVETICA, 18, Font.BOLD);
            Paragraph titulo = new Paragraph("Reporte de Puestos por Mes", fuenteTitulo);
            document.add(titulo);
            document.add(new Paragraph(" "));

            PdfPTable tabla = new PdfPTable(3);
            tabla.setWidthPercentage(100);
            Font fuenteHeader = new Font(Font.HELVETICA, 11, Font.BOLD);
            tabla.addCell(new com.lowagie.text.Phrase("Año", fuenteHeader));
            tabla.addCell(new com.lowagie.text.Phrase("Mes", fuenteHeader));
            tabla.addCell(new com.lowagie.text.Phrase("Puestos registrados", fuenteHeader));

            String[] meses = {"","Enero","Febrero","Marzo","Abril","Mayo","Junio",
                    "Julio","Agosto","Septiembre","Octubre","Noviembre","Diciembre"};

            for (Object[] fila : puestoRepository.contarPorMes()) {
                int mesNum = ((Number) fila[1]).intValue();
                tabla.addCell(String.valueOf(fila[0]));
                tabla.addCell(meses[mesNum]);
                tabla.addCell(String.valueOf(fila[2]));
            }

            document.add(tabla);
            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generando PDF", e);
        }
    }
}