package lld.elevator.panel;

import lld.elevator.panel.button.DownButton;
import lld.elevator.panel.button.FirstFloorButton;
import lld.elevator.panel.button.GroundFloorButton;
import lld.elevator.panel.button.SecondFloorButton;
import lld.elevator.panel.button.UpButton;

public class ExternalListPanel implements LiftPanel {
    public ExternalListPanel() {
        this.buttons.add(new UpButton());
        this.buttons.add(new DownButton());
    }
}
