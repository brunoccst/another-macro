package anothermacro

import anothermacro.logic.ShopOffer
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ShopOfferTest {
    private fun refusal(screen: String) = ShopOffer.refusal(screen, "Souvenir Pass", 10)

    @Test fun thePassAtTenMedals() {
        assertNull(refusal("souvenir shop souvenir pass held 0 required materials toto medal x 10 held 25 exchange"))
        assertNull(refusal("souvenir pass held 0 required materials toto medal x10 held 4 exchange"))
        // the "x" sign read as nothing
        assertNull(refusal("souvenir pass held 0 required materials toto medal 10 held 25 exchange"))
    }

    @Test fun anUpgradeInsteadOfThePass() {
        assertNotNull(refusal("souvenir shop toto watch held 0 required materials toto medal x 20 exchange"))
        assertNotNull("same price, another item", refusal("souvenir shop toto s sabre held 0 required materials toto medal x 10 exchange"))
    }

    @Test fun anotherPriceOrCurrency() {
        assertNotNull(refusal("souvenir pass held 0 required materials toto medal x 100 exchange"))
        assertNotNull(refusal("souvenir pass held 0 required materials toto medal x 30 exchange"))
        assertNotNull(refusal("souvenir pass held 0 required materials git x 10 exchange"))
        assertNotNull("no price read", refusal("souvenir pass held 0 required materials toto medal held 25 exchange"))
    }

    @Test fun thePassAmongOtherItems() {
        assertNotNull(refusal("toto watch required materials toto medal x 20 souvenir pass required materials toto medal x 10"))
    }
}
