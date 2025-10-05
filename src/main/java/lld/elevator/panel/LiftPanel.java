package lld.elevator.panel;

import lld.elevator.panel.display.LiftDisplay;
import lld.elevator.panel.button.Button;

import java.util.List;

public interface LiftPanel {
    List<Button> buttons = null;
    LiftDisplay display = null;
    
}
