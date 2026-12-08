package it.usna.shellyscan.view;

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

import it.usna.shellyscan.model.device.g4.ShellyIRController;
import it.usna.shellyscan.view.util.Msg;
import it.usna.swing.BusyCursor;

/**
 * used by it.usna.shellyscan.view.DevicesCommandCellEditor
 */
public class DialogIRCommands extends JDialog {
	private static final long serialVersionUID = 1L;

	public DialogIRCommands(final Window owner, ShellyIRController.IRDevice[] irDevices, ShellyIRController.IRDevice defIRDev) {
		super(owner, irDevices.length == 1 ? irDevices[0].getLabel() : /*LABELS.getString("dlg...Title")*/ "title", Dialog.ModalityType.MODELESS);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
		for(int i = 0; i < irDevices.length; i++) {
			ShellyIRController.IRDevice irDev = irDevices[i]; 
			JPanel dPanel = createPanel(irDev);

			String iconName = switch(irDev.getType()) { // tv, ac, fan, light, audio, projector, media_player, heater
			case "tv" -> "Tv16.png";
			case "ac" -> "Ac16.png";
			case "fan" -> "Nuke16.png";
			case "audio" -> "Sound16.png";
			case "heater" -> "Sun16.png";
			default -> null;
			};
			tabbedPane.add("", dPanel);
			ImageIcon icon = iconName != null ? new ImageIcon(DevicesTable.class.getResource("/images/" + iconName)) : null;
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
		JPanel p = new JPanel(new GridLayout(0, 3));
		for(ShellyIRController.IRCode code: irDev.getCodes()) {
			JButton button = new JButton(code.getName());
			button.addActionListener(e -> {
//				code.push();
				new Thread(() -> {
					try (var cur = new BusyCursor(this)) {
						button.setEnabled(false);
						String error = code.push();
						if(error != null) {
							Msg.errorMsg(this, error);
						}
					} finally {
						button.setEnabled(true);
					}
				}).start();
			});
			p.add(button);
		}
		return p;
	}
}

// https://www.softicons.com/web-icons/web-grey-buttons-by-axialis-team/tv-icon
// https://www.softicons.com/web-icons/web-grey-buttons-by-axialis-team/light-icon
// https://www.softicons.com/web-icons/web-grey-buttons-by-axialis-team/sound-on-icon
// https://www.softicons.com/web-icons/web-grey-buttons-by-axialis-team/weather-sun-icon
// https://www.softicons.com/web-icons/web-grey-buttons-by-axialis-team/nuke-icon (fan)