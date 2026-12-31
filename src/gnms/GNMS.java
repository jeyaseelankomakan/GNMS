  /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package gnms;

/**
 *
 * @author sagil
 */
public class GNMS {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // Apply global UI theme before any window opens
        UITheme.applyGlobal();
        java.awt.EventQueue.invokeLater(() -> {
            new welcome().setVisible(true);
        });
    }
    
}
