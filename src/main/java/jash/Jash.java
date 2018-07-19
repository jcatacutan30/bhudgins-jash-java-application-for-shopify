package jash;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;

import hudgins.bobby.application.Installation;
import hudgins.bobby.data.BProp;
import hudgins.bobby.logging.JLog;
import jash.helpers.Helper;
import jash.ui.MainUI;

public class Jash extends Helper {
	
	public static void main(String[] args) {

		try {
			
			checkInstallation();
			
		} catch (Exception exc) {
			
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
		
		MainUI ui = new MainUI();
		ui.setVisible(true);;
	}
	
	private static void checkInstallation() throws Exception {

		try {
			Installation.setApplication(Jash.class);
			Installation.install();
		} catch (IOException | URISyntaxException exc) {
			throw new Exception("Installation error: " + exc.getMessage());
		}
		
		try {
			
			BProp.loadProperties();
			
			try {
				Installation.update(BProp.get("updateServer"), BProp.get("applicationVersion"));
			}
			catch (Exception exc) {
				JLog.error("Update Error");
				JLog.printStackTrace(exc);
			}
			
		} catch (IOException e) {
			throw new Exception("Unable to load application properties. " + e.getMessage());
		}
	}
	
	public static void updateConfig(Path path) {
		
	}
}
