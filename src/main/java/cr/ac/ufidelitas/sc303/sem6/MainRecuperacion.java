package cr.ac.ufidelitas.sc303.sem6;

import cr.ac.ufidelitas.sc303.sem6.dao.RecuperacionMySqlDAO;
import cr.ac.ufidelitas.sc303.sem6.formularios.FrmRecuperarClave;
import cr.ac.ufidelitas.sc303.sem6.puertos.IRecuperacionRepositorio;

import javax.swing.SwingUtilities;

public class MainRecuperacion {

    public static void main(String[] args) {

        IRecuperacionRepositorio repositorio =
                new RecuperacionMySqlDAO();

        SwingUtilities.invokeLater(() -> {
            new FrmRecuperarClave(repositorio).setVisible(true);
        });
    }
}