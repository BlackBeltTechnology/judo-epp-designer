package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

public class TemporaryThing extends Composite {

	/**
	 * Create the composite.
	 * @param parent
	 * @param style
	 */
	public TemporaryThing(Composite parent) {
		super(parent, SWT.BORDER);
		setLayout(new GridLayout(1, false));
		
		Composite projectNameComposite = new Composite(this, SWT.NONE);
		projectNameComposite.setLayout(new GridLayout(2, false));
		projectNameComposite.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 1, 1));
		
		Label projectNameLabel = new Label(projectNameComposite, SWT.NONE);
		projectNameLabel.setLayoutData(new GridData(SWT.RIGHT, SWT.CENTER, false, false, 1, 1));
		projectNameLabel.setText("Project name:");
		
		Text projectNameText = new Text(projectNameComposite, SWT.BORDER);
		projectNameText.setText("Judo_Default_Project");
		projectNameText.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 1, 1));
		
		Composite projectTempateComposite = new Composite(this, SWT.NONE);
		projectTempateComposite.setLayout(new GridLayout(2, false));
		projectTempateComposite.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 1, 1));
		
		Label projectTemplateLabel = new Label(projectTempateComposite, SWT.NONE);
		projectTemplateLabel.setLayoutData(new GridData(SWT.RIGHT, SWT.CENTER, false, false, 1, 1));
		projectTemplateLabel.setText("Project template:");
		
		Combo projectTemplateCombo = new Combo(projectTempateComposite, SWT.NONE);
		projectTemplateCombo.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 1, 1));
		
		Composite demoAccessPointComposite = new Composite(this, SWT.NONE);
		demoAccessPointComposite.setLayout(new GridLayout(1, false));
		demoAccessPointComposite.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 1, 1));
		
		Button demoAccessPointCheckbox = new Button(demoAccessPointComposite, SWT.CHECK);
		demoAccessPointCheckbox.setText("include demoAccessPoint");

	}

	@Override
	protected void checkSubclass() {
		// Disable the check that prevents subclassing of SWT components
	}
}
