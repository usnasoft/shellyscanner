package it.usna.shellyscan.view.ircontroller;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;

import it.usna.shellyscan.model.device.g4.ShellyIRController;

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
	private final JButton btnPower = new JButton(new ImageIcon(IRRemoteStructuredPanel.class.getResource("/images/StandbyOn24.png")));
	private final JButton btnOff = new JButton("Off", new ImageIcon(IRRemoteStructuredPanel.class.getResource("/images/Standby24.png")));
	private final JButton btnVolLess = new JButton(new ImageIcon(IRRemoteStructuredPanel.class.getResource("/images/SoundLess24.png")));
	private final JButton btnMute = new JButton(new ImageIcon(IRRemoteStructuredPanel.class.getResource("/images/SoundMute24.png")));
	private final JButton btnVolMore = new JButton(new ImageIcon(IRRemoteStructuredPanel.class.getResource("/images/SoundMore24.png")));
	private final JButton btnChannelUp = new JButton("ch +");
	private final JButton btnChannelLess = new JButton("ch -");
	private final JButton btnHome = new JButton(new ImageIcon(IRRemoteStructuredPanel.class.getResource("/images/Home24.png")));

	private final Map<String, JButton> buttons = Map.ofEntries(
			Map.entry(ShellyIRController.IRCode.FUN_POWER, btnPower),
			Map.entry(ShellyIRController.IRCode.FUN_OFF, btnOff),
			Map.entry(ShellyIRController.IRCode.FUN_HOME, btnHome), 
			Map.entry(ShellyIRController.IRCode.FUN_UP, btnUp),
			Map.entry(ShellyIRController.IRCode.FUN_DOWN, btnDown),
			Map.entry(ShellyIRController.IRCode.FUN_LEFT, btnLeft),
			Map.entry(ShellyIRController.IRCode.FUN_RIGHT, btnRight),
			Map.entry(ShellyIRController.IRCode.FUN_OK, btnOk),
			Map.entry(ShellyIRController.IRCode.FUN_VOLUP, btnVolMore),
			Map.entry(ShellyIRController.IRCode.FUN_VOLDOWN, btnVolLess),
			Map.entry(ShellyIRController.IRCode.FUN_VOLMUTE, btnMute),
			Map.entry(ShellyIRController.IRCode.FUN_CHANNELDOWN, btnChannelLess),
			Map.entry(ShellyIRController.IRCode.FUN_CHANNELUP, btnChannelUp)
			);
	

	public IRRemoteStructuredPanel() {
		GridBagLayout gridBagLayout = new GridBagLayout();
		gridBagLayout.columnWidths = new int[]{50, 50, 0, 0, 0, 50, 50/*, 0*/};
		gridBagLayout.rowHeights = new int[]{0, 0, 0, 0, 0, 0, 0};
//		gridBagLayout.columnWeights = new double[]{100.0, 0.0, 0.0, 0.0, 0.0, 0.0, 100.0/*, Double.MIN_VALUE*/};
		gridBagLayout.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE};
		setLayout(gridBagLayout);

		btnPower.setVisible(false);
		btnPower.setContentAreaFilled(false);
		GridBagConstraints gbc_btnPower = new GridBagConstraints();
		gbc_btnPower.gridx = 1;
		gbc_btnPower.gridy = 0;
		add(btnPower, gbc_btnPower);

		btnOff.setVisible(false);
		btnOff.setContentAreaFilled(false);
		GridBagConstraints gbc_btnOff = new GridBagConstraints();
		gbc_btnOff.gridx = 2;
		gbc_btnOff.gridy = 0;
		add(btnOff, gbc_btnOff);
		
		btnHome.setVisible(false);
		btnHome.setContentAreaFilled(false);
		GridBagConstraints gbc_btnHome = new GridBagConstraints();
		gbc_btnHome.gridx = 5;
		gbc_btnHome.gridy = 0;
		add(btnHome, gbc_btnHome);

		btnUp.setVisible(false);
		btnUp.setContentAreaFilled(false);
		GridBagConstraints gbc_btnUp = new GridBagConstraints();
		gbc_btnUp.gridx = 3;
		gbc_btnUp.gridy = 1;
		add(btnUp, gbc_btnUp);

		btnLeft.setVisible(false);
		btnLeft.setContentAreaFilled(false);
		GridBagConstraints gbc_btnLeft = new GridBagConstraints();
		gbc_btnLeft.gridx = 2;
		gbc_btnLeft.gridy = 2;
		add(btnLeft, gbc_btnLeft);
		
		btnOk.setVisible(false);
		GridBagConstraints gbc_btnOk = new GridBagConstraints();
		gbc_btnOk.gridx = 3;
		gbc_btnOk.gridy = 2;
		add(btnOk, gbc_btnOk);

		btnRight.setVisible(false);
		btnRight.setContentAreaFilled(false);
		GridBagConstraints gbc_btnRight = new GridBagConstraints();
		gbc_btnRight.gridx = 4;
		gbc_btnRight.gridy = 2;
		add(btnRight, gbc_btnRight);

		btnDown.setVisible(false);
		btnDown.setContentAreaFilled(false);
		GridBagConstraints gbc_btnDown = new GridBagConstraints();
		gbc_btnDown.gridx = 3;
		gbc_btnDown.gridy = 3;
		add(btnDown, gbc_btnDown);
		
		btnVolLess.setVisible(false);
		btnVolLess.setBorder(BorderFactory.createEmptyBorder(2, 1, 2, 1));
		GridBagConstraints gbc_btnVolLess = new GridBagConstraints();
		gbc_btnVolLess.fill = GridBagConstraints.HORIZONTAL;
		gbc_btnVolLess.gridx = 1;
		gbc_btnVolLess.gridy = 4;
		add(btnVolLess, gbc_btnVolLess);
		
		btnMute.setVisible(false);
		btnMute.setBorder(BorderFactory.createEmptyBorder(2, 1, 2, 1));
		GridBagConstraints gbc_btnMute = new GridBagConstraints();
		gbc_btnMute.fill = GridBagConstraints.HORIZONTAL;
		gbc_btnMute.gridx = 3;
		gbc_btnMute.gridy = 4;
		add(btnMute, gbc_btnMute);
		
		btnVolMore.setVisible(false);
		btnVolMore.setBorder(BorderFactory.createEmptyBorder(2, 1, 2, 1));
		GridBagConstraints gbc_btnVolMore = new GridBagConstraints();
		gbc_btnVolMore.fill = GridBagConstraints.HORIZONTAL;
		gbc_btnVolMore.gridx = 5;
		gbc_btnVolMore.gridy = 4;
		add(btnVolMore, gbc_btnVolMore);
		
		btnChannelLess.setVisible(false);
		btnChannelLess.setBorder(BorderFactory.createEmptyBorder(6, 1, 6, 1));
		GridBagConstraints gbc_btnChannelLess = new GridBagConstraints();
		gbc_btnChannelLess.fill = GridBagConstraints.HORIZONTAL;
		gbc_btnChannelLess.gridx = 1;
		gbc_btnChannelLess.gridy = 5;
		add(btnChannelLess, gbc_btnChannelLess);
		
		btnChannelUp.setVisible(false);
		btnChannelUp.setBorder(BorderFactory.createEmptyBorder(6, 1, 6, 1));
		GridBagConstraints gbc_btnChannelUp = new GridBagConstraints();
		gbc_btnChannelUp.fill = GridBagConstraints.HORIZONTAL;
		gbc_btnChannelUp.gridx = 5;
		gbc_btnChannelUp.gridy = 5;
		add(btnChannelUp, gbc_btnChannelUp);
		
//		setBackground(Color.CYAN);
	}
	
	/**
	 * Given a function name activate its specific button and return its reference of null if the function is not 
	 * @param function
	 * @return
	 */
	public JButton activateFunction(String function) {
		JButton b = buttons.get(function);
		if(b != null) {
			b.setVisible(true);
		}
		return b;
	}
}