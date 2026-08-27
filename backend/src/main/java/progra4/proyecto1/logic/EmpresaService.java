package progra4.proyecto1.logic;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import progra4.proyecto1.data.Empresa;
import progra4.proyecto1.data.EmpresaRepository;
import java.util.List;

/*@Autowired → para que Spring conecte clases automáticamente
 @Service → para marcar esta clase como un Service
 Empresa y EmpresaRepository → Se importan porque se van a utilizar en esta clase
 List → para poder usar listas de Java*/

@Service
/*`@Service` le dice a Spring: Esta clase contiene la lógica del negocio*/

public class EmpresaService {

    @Autowired
    private EmpresaRepository empresaRepository;
    /*@Autowired le dice a Spring: Crea un objeto EmpresaRepository y pónmelo aquí automáticamente */

    // BCryptPasswordEncoder inyectado desde SecurityConfig
    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Empresa> obtenerPendientes() {
        return empresaRepository.findByAprobada(false);
    }

    public void registrar(Empresa empresa) {
        empresa.setAprobada(false);
        // Hashear la clave con BCrypt antes de guardar en la BD
        empresa.setClave(passwordEncoder.encode(empresa.getClave()));
        empresaRepository.save(empresa);
    }

    public Empresa buscarPorCorreo(String correo) {
        return empresaRepository.findByCorreo(correo);
    }

    /**
     * Verifica las credenciales de la empresa para el login.
     * Usa BCrypt para comparar la clave ingresada con el hash en la BD.
     * Retorna la empresa si las credenciales son correctas y está aprobada, null si no.
     */
    public Empresa verificarLogin(String correo, String clave) {
        Empresa empresa = empresaRepository.findByCorreo(correo);
        if (empresa != null && passwordEncoder.matches(clave, empresa.getClave()) && empresa.isAprobada()) {
            return empresa;
        }
        return null;
    }

    public void aprobar(Long id) {
        Empresa empresa = empresaRepository.findById(id).orElse(null);
        if (empresa != null) {
            empresa.setAprobada(true);
            empresaRepository.save(empresa);
        }
    }

    public Empresa buscarPorId(Long id) {
        return empresaRepository.findById(id).orElse(null);
    }

}