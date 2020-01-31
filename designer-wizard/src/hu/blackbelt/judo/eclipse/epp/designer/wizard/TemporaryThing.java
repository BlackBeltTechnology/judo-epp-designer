package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;
import org.eclipse.wb.swt.SWTResourceManager;

public class TemporaryThing extends Composite {

	/**
	 * Create the composite.
	 * @param parent
	 * @param style
	 */
	public TemporaryThing(Composite parent) {
		super(parent, SWT.BORDER);
		setLayout(new GridLayout(2, false));
		
		Label projectNameLabel = new Label(this, SWT.NONE);
		projectNameLabel.setText("Project name:");
		
		Text projectNameText = new Text(this, SWT.BORDER);
		projectNameText.setText("Default_Judo_Project");
		projectNameText.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 1, 1));
		
		Label projectTemplateLabel = new Label(this, SWT.NONE);
		projectTemplateLabel.setText("Project template:");
		
		Combo projectTemplateDropDown = new Combo(this, SWT.READ_ONLY);
		projectTemplateDropDown.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 1, 1));
		new Label(this, SWT.NONE);
		
		Label projectTemplateDescription = new Label(this, SWT.NONE);
		projectTemplateDescription.setFont(SWTResourceManager.getFont("Ubuntu", 9, SWT.ITALIC));
		projectTemplateDescription.setText("<add some description here>");
		new Label(this, SWT.NONE);
		
		Button demoAccessPointCheckBox = new Button(this, SWT.CHECK);
		demoAccessPointCheckBox.setText("include demoAccessPoint");
		new Label(this, SWT.NONE);
		
		Label demoAccessPointDescription = new Label(this, SWT.NONE);
		demoAccessPointDescription.setText("<add some description here>");
		demoAccessPointDescription.setFont(SWTResourceManager.getFont("Ubuntu", 9, SWT.ITALIC));

	}

	@Override
	protected void checkSubclass() {
		// Disable the check that prevents subclassing of SWT components
	}
}
