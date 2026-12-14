package it.usna.shellyscan.view.ircontroller;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

import it.usna.shellyscan.Main;
import it.usna.shellyscan.model.device.g4.ShellyIRController;
import it.usna.shellyscan.view.util.Msg;
import it.usna.swing.BusyCursor;

/**
 * used by it.usna.shellyscan.view.DevicesCommandCellEditor
 */
public class DialogIRCommands extends JDialog {
	private static final long serialVersionUID = 1L;

	public DialogIRCommands(final Window owner, ShellyIRController.IRDevice[] irDevices, ShellyIRController.IRDevice defIRDev) {
		super(owner, irDevices.length == 1 ? irDevices[0].getLabel() : Main.LABELS.getString("dlgIRControllerTitle"), Dialog.ModalityType.MODELESS);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		
		JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
		for(int i = 0; i < irDevices.length; i++) {
			ShellyIRController.IRDevice irDev = irDevices[i]; 
			JPanel dPanel = createPanel(irDev);

			String iconName = switch(irDev.getType()) { // tv, ac, fan, light, audio, projector, media_player, heater
			case "tv" -> "Tv16.png";
			case "ac" -> "Cdz16.png";
			case "fan" -> "Nuke16.png";
			case "light" -> "Light16.png";
			case "audio" -> "Sound16.png";
			// projector
			// media_player
			case "heater" -> "Sun16.png";
			default -> null;
			};
			tabbedPane.add("", dPanel);
			ImageIcon icon = iconName != null ? new ImageIcon(DialogIRCommands.class.getResource("/images/" + iconName)) : null;
			JLabel tabLabel = new JLabel(irDev.getLabel(), icon, SwingConstants.RIGHT);
			tabbedPane.setTabComponentAt(i, tabLabel);
			if(irDev.equals(defIRDev)) {
				tabbedPane.setSelectedComponent(dPanel);
			}
		}
		
		rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "escape_close");
		rootPane.getActionMap().put("escape_close", new AbstractAction() {
			private static final long serialVersionUID = 1L;
			@Override
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		setContentPane(tabbedPane);
		
		pack();
		setLocationRelativeTo(owner);
		setVisible(true);
	}
	
	private JPanel createPanel(ShellyIRController.IRDevice irDev) {
		JPanel devPanel = new JPanel(new BorderLayout());
		IRRemoteStructuredPanel structuredPanel = new IRRemoteStructuredPanel();
		JPanel buttonsPanel = new JPanel(new GridLayout(0, 3));
		for(ShellyIRController.IRCode code: irDev.getCodes()) {
			JButton specialButton = structuredPanel.activateFunction(code.getFunction());
			JButton button;
			if(specialButton != null) {
				button = specialButton;
			} else {
				button = new JButton(code.getName());
				buttonsPanel.add(button);
			}
			button.addActionListener(e -> {
				new Thread(() -> {
					try (var cur = new BusyCursor(this)) {
						button.setEnabled(false);
						String error = code.emit();
						if(error != null) {
							Msg.errorMsg(this, error);
						}
					} finally {
						button.setEnabled(true);
					}
				}).start();
			});
		}
		devPanel.add(structuredPanel, BorderLayout.NORTH);
		devPanel.add(buttonsPanel, BorderLayout.CENTER);
		return devPanel;
	}
}