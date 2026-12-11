package it.usna.shellyscan.view.ircontroller;

import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.Map;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;

import it.usna.shellyscan.model.device.g4.ShellyIRController;
import java.awt.Insets;

/**
 * This panel show buttons with known function in a more pleasant way
 */
public class IRRemoteStructuredPanel extends JPanel {
	private static final long serialVersionUID = 1L;
	private final JButton btnUp = new JButton(new ImageIcon(IRRemoteStructuredPanel.class.getResource("/images/Up24.png")));
	private final JButton btnLeft = new JButton(new ImageIcon(IRRemoteStructuredPanel.class.getResource("/images/Left24.png")));
	private final JButton btnOk = new JButton("OK");
	private final JButton btnRight = new JButton(new ImageIcon(IRRemoteStructuredPanel.class.getResource("/images/Play24.png")));
	private final JButton btnDown = new JButton(new ImageIcon(IRRemoteStructuredPanel.class.getResource("/images/Down24.png")));
	private final JButton btnPower = new JButton(/*"POWER"*/new ImageIcon(IRRemoteStructuredPanel.class.getResource("/images/StandbyOn24.png")));
	private final JButton btnOff = new JButton(new ImageIcon(IRRemoteStructuredPanel.class.getResource("/images/Standby24.png")));
	
	private final Map<String, JButton> buttons = Map.of(
			ShellyIRController.IRCode.FUN_POWER, btnPower, 
			ShellyIRController.IRCode.FUN_UP, btnUp,
			ShellyIRController.IRCode.FUN_DOWN, btnDown,
			ShellyIRController.IRCode.FUN_LEFT, btnLeft,
			ShellyIRController.IRCode.FUN_RIGHT, btnRight,
			ShellyIRController.IRCode.FUN_OK, btnOk
			);
	
	
	public IRRemoteStructuredPanel() {
		GridBagLayout gridBagLayout = new GridBagLayout();
		gridBagLayout.columnWidths = new int[]{0, 0, 0, 0};
		gridBagLayout.rowHeights = new int[]{0, 0, 0, 0, 0};
		gridBagLayout.columnWeights = new double[]{0.0, 0.0, 0.0, Double.MIN_VALUE};
		gridBagLayout.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE};
		setLayout(gridBagLayout);
		
		btnPower.setEnabled(false);
		btnPower.setContentAreaFilled(false);
		GridBagConstraints gbc_btnPower = new GridBagConstraints();
		gbc_btnPower.insets = new Insets(0, 0, 0, 0);
		gbc_btnPower.gridx = 0;
		gbc_btnPower.gridy = 0;
		add(btnPower, gbc_btnPower);

		btnOff.setEnabled(false);
		btnOff.setContentAreaFilled(false);
		GridBagConstraints gbc_btnOff = new GridBagConstraints();
		gbc_btnOff.insets = new Insets(0, 0, 0, 0);
		gbc_btnOff.gridx = 1;
		gbc_btnOff.gridy = 0;
		add(btnOff, gbc_btnOff);

//		btnUp.setEnabled(false);
		btnUp.setContentAreaFilled(false);
		GridBagConstraints gbc_btnUp = new GridBagConstraints();
		gbc_btnUp.insets = new Insets(0, 0, 0, 0);
		gbc_btnUp.gridx = 1;
		gbc_btnUp.gridy = 1;
		add(btnUp, gbc_btnUp);

//		btnLeft.setEnabled(false);
		btnLeft.setContentAreaFilled(false);
		GridBagConstraints gbc_btnLeft = new GridBagConstraints();
		gbc_btnLeft.insets = new Insets(0, 0, 0, 0);
		gbc_btnLeft.gridx = 0;
		gbc_btnLeft.gridy = 2;
		add(btnLeft, gbc_btnLeft);
		
		btnOk.setEnabled(false);
		GridBagConstraints gbc_btnOk = new GridBagConstraints();
		gbc_btnOk.insets = new Insets(0, 0, 0, 0);
		gbc_btnOk.gridx = 1;
		gbc_btnOk.gridy = 2;
		add(btnOk, gbc_btnOk);

//		btnRight.setEnabled(false);
		btnRight.setContentAreaFilled(false);
		GridBagConstraints gbc_btnRight = new GridBagConstraints();
		gbc_btnRight.insets = new Insets(0, 0, 0, 0);
		gbc_btnRight.gridx = 2;
		gbc_btnRight.gridy = 2;
		add(btnRight, gbc_btnRight);

//		btnDown.setEnabled(false);
		btnDown.setContentAreaFilled(false);
		GridBagConstraints gbc_btnDown = new GridBagConstraints();
		gbc_btnDown.insets = new Insets(0, 0, 0, 0);
		gbc_btnDown.gridx = 1;
		gbc_btnDown.gridy = 3;
		add(btnDown, gbc_btnDown);
		
		setBackground(Color.CYAN);
	}
	
	/**
	 * Given a function name activate its specific button and return its reference of null if the function is not 
	 * @param function
	 * @return
	 */
	public JButton activateFunction(String function) {
		JButton b = buttons.get(function);
		if(b != null) {
			b.setEnabled(true);
		}
		return b;
	}
}