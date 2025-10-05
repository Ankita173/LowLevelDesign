package lld.elevator.panel;

import lld.elevator.panel.button.FirstFloorButton;
import lld.elevator.panel.button.GroundFloorButton;
import lld.elevator.panel.button.SecondFloorButton;

public class InternalListPanel implements LiftPanel{
    public InternalListPanel() {
        this.buttons.add(new GroundFloorButton());
        this.buttons.add(new FirstFloorButton());
        this.buttons.add(new SecondFloorButton());
    }
}
