package ch.unisg.pitas.auctionhouse.application.port.in.credits;

import ch.unisg.pitas.common.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@EqualsAndHashCode(callSuper = false)
public class UpdateCreditsCommand extends SelfValidating<UpdateCreditsCommand> {

    @NotNull
    Integer amount;

    public UpdateCreditsCommand(Integer amount) {
        this.amount = amount;
        this.validateSelf();
    }
}
