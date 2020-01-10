package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static org.eclipse.core.resources.ResourcesPlugin.getWorkspace;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.events.KeyListener;
import org.eclipse.swt.events.MouseEvent;
import org.eclipse.swt.events.MouseListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.Text;

public class EsmModelWizardPageOne extends WizardPage {
	public static final String WORKSPACE_ROOT_LOCATION_STRING = getWorkspace().getRoot().getLocation().toString();
	public static final String REGEX = "^[a-zA-Z](_?[0-9a-zA-Z])*$";
	public static final String REGEX_DESCRIPTION = 
			"Name's length must be at least 1 character and can contain: "
			+ "English letters (a-z, A-Z)" 
			+ ", digits (0-9) (but cannot start with digit)"
			+ ", underscore (_) (only one between any two character).";

	private static String DEFAULT_TEMPLATE;
	public static final String NEW_TEMPLATE = "New empty project";
	public static final String DEFAULT_PROJECT_NAME = "Judo_Default_Project";

	private static final String PROPERTY_NAME = "Template-location:";
	
	private Composite container;
	private Text projectNameText;
	private Combo dropDownMenu;

	private ArrayList<IFile> modelTemplates;
	
	private File settingFile;
	
	//private Composite myParent;

	public EsmModelWizardPageOne() {
		super("Create new Judo project");
		setTitle("Create new Judo project");
		setDescription("Name the new Judo project and select a template or create a new one.");
	}

	@Override
	public void createControl(Composite parent) {
		//myParent = parent;
		
		container = new Composite(parent, SWT.NONE);

		GridLayout layout = new GridLayout(2, false);
		GridData gd = new GridData(GridData.FILL_HORIZONTAL);
		container.setLayout(layout);

		/*
		 *               |--------------------| 
		 * Project name: | projectName        | 
		 *               |--------------------|
		 */
		Label projectNameLabel = new Label(container, SWT.NONE);
		projectNameLabel.setText("Project name: ");

		projectNameText = new Text(container, SWT.BORDER | SWT.SINGLE);
		projectNameText.setText(generateDefaultName());
		projectNameText.selectAll();
		projectNameText.setFocus();
		projectNameText.setToolTipText(REGEX_DESCRIPTION);

		projectNameText.addKeyListener(new KeyListener() {
			@Override
			public void keyPressed(KeyEvent e) {
			}

			@Override
			public void keyReleased(KeyEvent e) {
				if (projectNameCheck(projectNameText.getText())) {
					projectNameText.setForeground(null);
				} else {
					projectNameText.setForeground(new Color(Display.getCurrent(), 255, 0, 0));
				}
			}
		});

		projectNameText.setLayoutData(gd);

		/*
		 *                   |---------------------------------------| 
		 * Project template: | /projectName/model/projectName.model  |
		 *                   |---------------------------------------|
		 */
		Label dropDownMenuLabel = new Label(container, SWT.NONE);
		dropDownMenu = new Combo(container, SWT.DROP_DOWN);
		dropDownMenu.setLayoutData(gd);

		dropDownMenuLabel.setText("Project template: ");
		configureDefaultTemplate(parent);
		
		dropDownMenu.addKeyListener(new KeyListener() {
			@Override
			public void keyPressed(KeyEvent e) {
				// TODO Auto-generated method stub
			}
			
			@Override
				public void keyReleased(KeyEvent e) {
				if (searchModel(dropDownMenu.getText())) {
					dropDownMenu.setForeground(null);
					setPageComplete(true);
					setErrorMessage(null);
				} else {
					dropDownMenu.setForeground(new Color(Display.getCurrent(), 255, 0, 0));
				}
			}
		});
		
		dropDownMenu.addMouseListener(new MouseListener() {
			
			@Override
			public void mouseUp(MouseEvent e) {
				if(dropDownMenu.getText().equals(NEW_TEMPLATE)) {
					setErrorMessage(null);
					dropDownMenu.setForeground(null);
					setPageComplete(true);
					return;
				}
				try {
					for (IProject projects : getWorkspace().getRoot().getProjects()) {
						for (IResource resource : projects.getFolder("model").members()) {
							if (resource instanceof IFile) {
								IFile file = (IFile) resource;

								if (file.getFullPath().toString().equals(dropDownMenu.getText())) {
									setErrorMessage(null);
									dropDownMenu.setForeground(null);
									setPageComplete(true);
									return;
								}
							}
						}
					}
				} catch (CoreException error) {
					MessageBox msg = new MessageBox(parent.getShell(), ERROR);
					msg.setMessage("An error occured during checking templates in the workspace directory: "
							+ error.getMessage());
					msg.open();
				}
			}
			
			@Override
			public void mouseDown(MouseEvent e) {
				// TODO Auto-generated method stub
				
			}
			
			@Override
			public void mouseDoubleClick(MouseEvent e) {
				// TODO Auto-generated method stub
				
			}
		});
		
		dropDownMenu.add(NEW_TEMPLATE);
		collectTemplates(parent);
		dropDownMenu.setText(DEFAULT_TEMPLATE);

		setControl(container);
		setPageComplete(true);
		
	}

	public String getTemplate() {
		return dropDownMenu.getText();
	}

	public String getProjectName() {
		return projectNameText.getText();
	}

	public ArrayList<IFile> getModelTemplates() {
		return modelTemplates;
	}

	//////////////////////////
	//    HELPER METHODS    //
	//////////////////////////
	
	private void collectTemplates(Composite parent) {
		modelTemplates = new ArrayList<IFile>();
		modelTemplates.clear();
		try {
			for (IProject projects : getWorkspace().getRoot().getProjects()) {
				for (IResource resource : projects.getFolder("model").members()) {
					if (resource instanceof IFile) {
						IFile file = (IFile) resource;
						String name = file.getName();

						if (name.contains(".model") && name.split("\\.")[0].matches(REGEX)) {
							dropDownMenu.add(file.getFullPath().toString());
							modelTemplates.add(file);
						}
					}
				}
			}
			//collect default templates from elsewhere too
		} catch (CoreException e) {
			MessageBox msg = new MessageBox(parent.getShell(), ERROR);
			msg.setMessage("An error occured during collecting templates in the workspace directory: "
					+ e.getMessage());
			msg.open();
		}
	}
	
	private boolean searchModel(final String path) {
		if(path.isEmpty()) {
			setErrorMessage("Project template cannot be empty");
			return false;
		}
		File model = new File(WORKSPACE_ROOT_LOCATION_STRING + path);
		if(!dropDownMenu.getText().equals(NEW_TEMPLATE) && !model.exists()) {
			setErrorMessage("Cannot find model");
			setPageComplete(false);
			return false;
		}
		return true;
	}

	private boolean projectNameCheck(final String name) {
		setPageComplete(false);
		if (name.isEmpty()) {
			setErrorMessage("Project name can't be empty");
			return false;
		}
		if (!name.matches(REGEX)) {
			setErrorMessage("Invalid project name");
			return false;
		}
		final File isDirectoryExists = new File(WORKSPACE_ROOT_LOCATION_STRING, name);
		if(isDirectoryExists.exists() && isDirectoryExists.isDirectory()) {
			setErrorMessage("Project " + name + " already exists.");
			return false;
		}
		setErrorMessage(null);
		setPageComplete(true);
		return true;
	}

	private String generateDefaultName() {
		int i = 0;
		String toReturn = DEFAULT_PROJECT_NAME;
		while (!projectNameCheck(toReturn)) {
			toReturn = DEFAULT_PROJECT_NAME + "_" + (++i);
		}
		return toReturn;
	}
	
	private void configureDefaultTemplate(Composite parent) {
		// connect settingfile
		settingFile = new File(WORKSPACE_ROOT_LOCATION_STRING, ".setting");

		if (settingFile.exists()) {
			// if it exists then read template from it
			Scanner sc = null;
			try {
				sc = new Scanner(settingFile);
				if (sc.hasNextLine()) {
					// read template location
					String temp = sc.nextLine();
					if (temp.contains(PROPERTY_NAME)) {
						// create new if it's "default", try to use template otherwise
						DEFAULT_TEMPLATE = temp.split(":")[1].trim().equals("default") ? NEW_TEMPLATE
								: temp.split(":")[1].trim();
						if(!searchModel(DEFAULT_TEMPLATE)) {
							DEFAULT_TEMPLATE = NEW_TEMPLATE;
							MessageBox msg = new MessageBox(parent.getShell(), WARNING);
							msg.setMessage("Model given in setting file cannot be found");
							msg.open();
							setErrorMessage(null);
						}
					} else {
						//in case any disturbance create new setting file
						createSettingFile(parent);
						throw new Exception("missing template location from the 1st line");
					}
				} else {
					//in case any disturbance create new setting file
					createSettingFile(parent);
					throw new Exception("setting file is corrupted");
				}
			} catch (Exception e) {
				MessageBox msg = new MessageBox(parent.getShell(), WARNING);
				msg.setMessage("Unable to read setting file for templates: " + e.getMessage());
				msg.open();
				DEFAULT_TEMPLATE = NEW_TEMPLATE;
			} finally {
				if (sc != null) {
					sc.close();
				}
			}
		} else {
			// if it doens't exist create one (should happen only first run after build, or
			// if it's broken
			createSettingFile(parent);
		}
	}
	
	private void createSettingFile(Composite parent) {
		try {
			if(settingFile.exists()) {
				settingFile.delete();
			}
			settingFile.createNewFile();
			FileWriter fw = new FileWriter(settingFile);

			fw.append(PROPERTY_NAME + "default\n");
			fw.append("ex: /projectName/model/projectmodel.model (relative path from workspace)\n");
			fw.append("Modify this for your own risks.\n");

			fw.close();
		} catch (IOException e) {
			MessageBox msg = new MessageBox(parent.getShell(), WARNING);
			msg.setMessage("Unable to create setting file for templates: " + e.getMessage());
			msg.open();
		} finally {
			DEFAULT_TEMPLATE = NEW_TEMPLATE;
		}
	}
	
}
