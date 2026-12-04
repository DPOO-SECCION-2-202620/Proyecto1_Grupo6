package interfaz;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import modelo.usuarios.Usuario;

public class PanelLogin extends JPanel {

    private VentanaPrincipal principal;
    private JTextField txtUsuario;
    private JPasswordField txtPassword;

    public PanelLogin(VentanaPrincipal principal) {
        this.principal = principal;
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(new JLabel("Club Deportivo Séneca - Inicio de Sesión"), gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0;
        add(new JLabel("Login:"), gbc);
        gbc.gridx = 1;
        txtUsuario = new JTextField(15);
        add(txtUsuario, gbc);

        gbc.gridy = 2; gbc.gridx = 0;
        add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 1;
        txtPassword = new JPasswordField(15);
        add(txtPassword, gbc);

        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 2;
        JButton btnIngresar = new JButton("Ingresar");
        btnIngresar.addActionListener(e -> autenticar());
        add(btnIngresar, gbc);
    }

    private void autenticar() {
        String login = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());

        try {
            Usuario u = principal.getClub().autenticar(login, pass);
            txtUsuario.setText("");
            txtPassword.setText("");
            principal.iniciarSesion(u);
        } catch (IllegalArgumentException ex) {
            principal.mostrarError(ex.getMessage());
        }
    }
}