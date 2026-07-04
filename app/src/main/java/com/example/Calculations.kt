package com.example

import kotlin.math.ceil
import kotlin.math.floor

object Calculations {

    val FLUTE_TAKEUP_FACTORS = mapOf(
        "B" to 1.35,
        "C" to 1.43
    )

    // Maps Substance -> (FluteKey -> PricePerMeter)
    val PRICE_LIST = mapOf(
        // Single Wall
        "M100/M100/M100" to mapOf("Flute_B" to 3120.0, "Flute_C" to 3214.0),
        "K110/M100/M100" to mapOf("Flute_B" to 3279.0, "Flute_C" to 3372.0),
        "K110/M100/M90" to mapOf("Flute_B" to 3184.0, "Flute_C" to 3277.0),
        "K110/M100/K110" to mapOf("Flute_B" to 3442.0, "Flute_C" to 3535.0),
        "K110/M90/M100" to mapOf("Flute_B" to 3184.0, "Flute_C" to 3277.0),
        "K125/M100/M100" to mapOf("Flute_B" to 3421.0, "Flute_C" to 3515.0),
        "K125/M100/M125" to mapOf("Flute_B" to 3721.0, "Flute_C" to 3815.0),
        "M100/M100/K125" to mapOf("Flute_B" to 3421.0, "Flute_C" to 3515.0),
        "M100/M100/K110" to mapOf("Flute_B" to 3279.0, "Flute_C" to 3372.0),
        "K125/M100/K110" to mapOf("Flute_B" to 3587.0, "Flute_C" to 3680.0),
        "K125/M100/K125" to mapOf("Flute_B" to 3732.0, "Flute_C" to 3825.0),
        "K200/M100/M100" to mapOf("Flute_B" to 4134.0, "Flute_C" to 4227.0),
        "K200/M100/K110" to mapOf("Flute_B" to 4314.0, "Flute_C" to 4406.0),
        "K200/M100/K125" to mapOf("Flute_B" to 4459.0, "Flute_C" to 4551.0),
        "K200/M100/K200" to mapOf("Flute_B" to 5186.0, "Flute_C" to 5277.0),
        "K275/M100/M100" to mapOf("Flute_B" to 4879.0, "Flute_C" to 4971.0),
        "K275/M100/K110" to mapOf("Flute_B" to 5074.0, "Flute_C" to 5164.0),
        "K275/M100/K125" to mapOf("Flute_B" to 5220.0, "Flute_C" to 5311.0),
        "K275/M100/K275" to mapOf("Flute_B" to 6727.0, "Flute_C" to 6815.0),
        "M125/M100/M100" to mapOf("Flute_B" to 3420.0, "Flute_C" to 3514.0),
        "M125/M125/M100" to mapOf("Flute_B" to 3720.0, "Flute_C" to 3814.0),
        "M125/M125/M125" to mapOf("Flute_B" to 4020.0, "Flute_C" to 4114.0),
        "K110/M110/K110" to mapOf("Flute_B" to 3578.0, "Flute_C" to 3680.0),
        "M100/M100/M125" to mapOf("Flute_B" to 3420.0, "Flute_C" to 3514.0),
        "M100/M125/M125" to mapOf("Flute_B" to 3720.0, "Flute_C" to 3814.0),
        "K110/M125/M100" to mapOf("Flute_B" to 3579.0, "Flute_C" to 3672.0),
        "K110/M125/M125" to mapOf("Flute_B" to 3879.0, "Flute_C" to 3972.0),
        "K110/M100/M125" to mapOf("Flute_B" to 3579.0, "Flute_C" to 3672.0),
        "K110/M125/K110" to mapOf("Flute_B" to 3742.0, "Flute_C" to 3835.0),
        "K125/M125/M100" to mapOf("Flute_B" to 3721.0, "Flute_C" to 3815.0),
        "K125/M125/M125" to mapOf("Flute_B" to 4021.0, "Flute_C" to 4115.0),
        "K125/M125/K110" to mapOf("Flute_B" to 3887.0, "Flute_C" to 3980.0),
        "K125/M125/K125" to mapOf("Flute_B" to 4032.0, "Flute_C" to 4125.0),
        "K200/M125/M100" to mapOf("Flute_B" to 4434.0, "Flute_C" to 4527.0),
        "K200/M125/M125" to mapOf("Flute_B" to 4734.0, "Flute_C" to 4827.0),
        "K200/M100/M125" to mapOf("Flute_B" to 4434.0, "Flute_C" to 4527.0),
        "K200/M125/K110" to mapOf("Flute_B" to 4614.0, "Flute_C" to 4706.0),
        "K200/M125/K125" to mapOf("Flute_B" to 4759.0, "Flute_C" to 4851.0),
        "K200/M125/K200" to mapOf("Flute_B" to 5486.0, "Flute_C" to 5577.0),
        "K275/M125/M100" to mapOf("Flute_B" to 5179.0, "Flute_C" to 5271.0),
        "K275/M125/M125" to mapOf("Flute_B" to 5479.0, "Flute_C" to 5571.0),
        "K275/M100/M125" to mapOf("Flute_B" to 5179.0, "Flute_C" to 5271.0),
        "K275/M100/K135" to mapOf("Flute_B" to 5310.0, "Flute_C" to 5424.0),
        "K275/M125/K110" to mapOf("Flute_B" to 5374.0, "Flute_C" to 5464.0),
        "K275/M125/K125" to mapOf("Flute_B" to 5520.0, "Flute_C" to 5611.0),
        "K275/M125/K275" to mapOf("Flute_B" to 7027.0, "Flute_C" to 7115.0),
        "M125/M100/M125" to mapOf("Flute_B" to 3720.0, "Flute_C" to 3814.0),
        "M100/M125/M100" to mapOf("Flute_B" to 3420.0, "Flute_C" to 3514.0),
        "M90/M90/M90" to mapOf("Flute_B" to 2808.0, "Flute_C" to 2892.0),
        "M100/M90/M100" to mapOf("Flute_B" to 2994.0, "Flute_C" to 3078.0),
        "M100/M90/M90" to mapOf("Flute_B" to 2901.0, "Flute_C" to 2985.0),
        "M100/M100/M90" to mapOf("Flute_B" to 3028.0, "Flute_C" to 3121.0),
        "K110/M90/M90" to mapOf("Flute_B" to 3055.0, "Flute_C" to 3139.0),
        "M90/M90/K110" to mapOf("Flute_B" to 3055.0, "Flute_C" to 3139.0),
        "K110/M90/K110" to mapOf("Flute_B" to 3310.0, "Flute_C" to 3394.0),
        "K125/M90/M90" to mapOf("Flute_B" to 3199.0, "Flute_C" to 3282.0),
        "K125/M90/K110" to mapOf("Flute_B" to 3455.0, "Flute_C" to 3539.0),
        "K125/M90/K125" to mapOf("Flute_B" to 3602.0, "Flute_C" to 3684.0),
        "M80/M80/M80" to mapOf("Flute_B" to 2496.0, "Flute_C" to 2571.0),
        "M80/M90/M80" to mapOf("Flute_B" to 2623.0, "Flute_C" to 2706.0),
        "K110/M90/M80" to mapOf("Flute_B" to 3020.0, "Flute_C" to 3103.0),
        "K110/M80/M80" to mapOf("Flute_B" to 2832.0, "Flute_C" to 2906.0),
        "K110/M80/K110" to mapOf("Flute_B" to 3180.0, "Flute_C" to 3253.0),
        "K125/M90/M80" to mapOf("Flute_B" to 3165.0, "Flute_C" to 3249.0),
        "K125/M80/M80" to mapOf("Flute_B" to 2975.0, "Flute_C" to 3049.0),
        "K125/M80/K110" to mapOf("Flute_B" to 3325.0, "Flute_C" to 3399.0),
        "K125/M80/K125" to mapOf("Flute_B" to 3470.0, "Flute_C" to 3544.0),
        "K275/M150/K275" to mapOf("Flute_B" to 7422.0, "Flute_C" to 7560.0),
        "K200/M150/K200" to mapOf("Flute_B" to 5841.0, "Flute_C" to 5979.0),
        "K200/M100/K150" to mapOf("Flute_B" to 4729.0, "Flute_C" to 4844.0),
        "K150/M100/M100" to mapOf("Flute_B" to 3680.0, "Flute_C" to 3798.0),
        "K150/M125/M100" to mapOf("Flute_B" to 3980.0, "Flute_C" to 4098.0),
        "K150/M100/K110" to mapOf("Flute_B" to 3856.0, "Flute_C" to 3973.0),
        "K150/M125/K110" to mapOf("Flute_B" to 4156.0, "Flute_C" to 4273.0),
        "K150/M100/K125" to mapOf("Flute_B" to 4066.0, "Flute_C" to 4184.0),
        "K150/M125/K125" to mapOf("Flute_B" to 4366.0, "Flute_C" to 4484.0),
        "K150/M100/K150" to mapOf("Flute_B" to 4312.0, "Flute_C" to 4430.0),
        "K150/M125/K150" to mapOf("Flute_B" to 4612.0, "Flute_C" to 4730.0),
        "K125/M150/K125" to mapOf("Flute_B" to 4387.0, "Flute_C" to 4527.0),
        "K150/M150/K125" to mapOf("Flute_B" to 4555.0, "Flute_C" to 4670.0),
        "K150/M150/K150" to mapOf("Flute_B" to 4872.0, "Flute_C" to 5016.0),
        "K150/M135/K150" to mapOf("Flute_B" to 4675.0, "Flute_C" to 4800.0),
        "K150/M150/K135" to mapOf("Flute_B" to 4726.0, "Flute_C" to 4866.0),
        "K150/M125/M135" to mapOf("Flute_B" to 4292.0, "Flute_C" to 4384.0),
        "K150/M125/M125" to mapOf("Flute_B" to 4280.0, "Flute_C" to 4398.0),
        "M135/M100/M100" to mapOf("Flute_B" to 3465.0, "Flute_C" to 3582.0),
        "M135/M135/M100" to mapOf("Flute_B" to 3891.0, "Flute_C" to 4017.0),
        "M135/M135/M135" to mapOf("Flute_B" to 4217.0, "Flute_C" to 4343.0),
        "K135/M100/M100" to mapOf("Flute_B" to 3542.0, "Flute_C" to 3658.0),
        "K135/M135/M100" to mapOf("Flute_B" to 3970.0, "Flute_C" to 4096.0),
        "K135/M135/M135" to mapOf("Flute_B" to 4303.0, "Flute_C" to 4429.0),
        "K135/M100/K110" to mapOf("Flute_B" to 3715.0, "Flute_C" to 3832.0),
        "K135/M100/K125" to mapOf("Flute_B" to 3861.0, "Flute_C" to 3977.0),
        "K135/M125/K125" to mapOf("Flute_B" to 4161.0, "Flute_C" to 4277.0),
        "K135/M100/K135" to mapOf("Flute_B" to 3958.0, "Flute_C" to 4074.0),
        "K135/M135/K110" to mapOf("Flute_B" to 4146.0, "Flute_C" to 4273.0),
        "K135/M135/K125" to mapOf("Flute_B" to 4292.0, "Flute_C" to 4418.0),
        "K135/M135/K135" to mapOf("Flute_B" to 4389.0, "Flute_C" to 4515.0),
        "K150/M125/K135" to mapOf("Flute_B" to 4399.0, "Flute_C" to 4515.0),
        "K150/M135/K125" to mapOf("Flute_B" to 4432.0, "Flute_C" to 4558.0),
        "K135/M125/K135" to mapOf("Flute_B" to 4258.0, "Flute_C" to 4374.0),
        "K135/M125/M100" to mapOf("Flute_B" to 3842.0, "Flute_C" to 3958.0),
        "K200/M135/K135" to mapOf("Flute_B" to 5020.0, "Flute_C" to 5145.0),
        "K200/M135/K200" to mapOf("Flute_B" to 5651.0, "Flute_C" to 5775.0),
        "K275/M135/K275" to mapOf("Flute_B" to 7199.0, "Flute_C" to 7321.0),
        "K150/M135/K135" to mapOf("Flute_B" to 4529.0, "Flute_C" to 4655.0),
        "K200/M135/K150" to mapOf("Flute_B" to 5159.0, "Flute_C" to 5284.0),
        "K150/M100/K135" to mapOf("Flute_B" to 4098.0, "Flute_C" to 4215.0),
        "K275/K200/K275" to mapOf("Flute_B" to 8289.0, "Flute_C" to 8487.0),
        "WK140/M125/K110" to mapOf("Flute_B" to 4452.0, "Flute_C" to 4543.0),
        "K135/M90/M90" to mapOf("Flute_B" to 3293.0, "Flute_C" to 3377.0),
        "W140/M125/M100" to mapOf("Flute_B" to 4273.0, "Flute_C" to 4366.0),
        "W140/M90/K110" to mapOf("Flute_B" to 4007.0, "Flute_C" to 4088.0),
        "WK140/M100/K110" to mapOf("Flute_B" to 4152.0, "Flute_C" to 4243.0),
        "W140/M100/K125" to mapOf("Flute_B" to 4314.0, "Flute_C" to 4405.0),
        "W140/M100/W140" to mapOf("Flute_B" to 5073.0, "Flute_C" to 5160.0),
        "W140/M135/M135" to mapOf("Flute_B" to 4845.0, "Flute_C" to 4970.0),
        "W140/M100/M100" to mapOf("Flute_B" to 3973.0, "Flute_C" to 4065.0),
        "WK140/M100/M100" to mapOf("Flute_B" to 3973.0, "Flute_C" to 4065.0),
        "W140/M90/M90" to mapOf("Flute_B" to 3724.0, "Flute_C" to 3806.0),
        "W140/M125/K150" to mapOf("Flute_B" to 4948.0, "Flute_C" to 5063.0),
        "K200/M150/K150" to mapOf("Flute_B" to 5356.0, "Flute_C" to 5495.0),
        "K110/M110/M110" to mapOf("Flute_B" to 3502.0, "Flute_C" to 3605.0),
        "WK140/M100/K135" to mapOf("Flute_B" to 4422.0, "Flute_C" to 4512.0),
        "K275/M150/M100" to mapOf("Flute_B" to 5525.0, "Flute_C" to 5664.0),
        "K135/M125/M125" to mapOf("Flute_B" to 4142.0, "Flute_C" to 4258.0),
        "M90/M100/M90" to mapOf("Flute_B" to 2948.0, "Flute_C" to 3065.0),
        "K125/M135/M100" to mapOf("Flute_B" to 3871.0, "Flute_C" to 3997.0),
        "M150/M150/M150" to mapOf("Flute_B" to 4680.0, "Flute_C" to 4820.0),
        "WK150/M100/M100" to mapOf("Flute_B" to 4085.0, "Flute_C" to 4176.0),
        "WK150/M100/K110" to mapOf("Flute_B" to 4280.0, "Flute_C" to 4372.0),
        "WK150/M100/K125" to mapOf("Flute_B" to 4489.0, "Flute_C" to 4580.0),
        "WK150/M100/K200" to mapOf("Flute_B" to 5130.0, "Flute_C" to 5223.0),
        "WK150/M100/K275" to mapOf("Flute_B" to 6300.0, "Flute_C" to 6395.0),
        "WK150/M100/WK150" to mapOf("Flute_B" to 5420.0, "Flute_C" to 5520.0),
        "WK200/M100/M100" to mapOf("Flute_B" to 4605.0, "Flute_C" to 4698.0),
        "WK200/M100/K110" to mapOf("Flute_B" to 4801.0, "Flute_C" to 4893.0),
        "WK200/M100/K125" to mapOf("Flute_B" to 5010.0, "Flute_C" to 5101.0),
        "WK200/M100/K200" to mapOf("Flute_B" to 5652.0, "Flute_C" to 5744.0),
        "WK200/M100/K275" to mapOf("Flute_B" to 6841.0, "Flute_C" to 6936.0),
        "WK200/M100/WK150" to mapOf("Flute_B" to 5980.0, "Flute_C" to 6079.0),
        "WK200/M100/WK200" to mapOf("Flute_B" to 6540.0, "Flute_C" to 6639.0),
        "W140/M100/K125" to mapOf("Flute_B" to 4314.0, "Flute_C" to 4405.0),
        "WK140/M100/K200" to mapOf("Flute_B" to 5123.0, "Flute_C" to 5210.0),
        "WK140/M100/K275" to mapOf("Flute_B" to 6167.0, "Flute_C" to 6248.0),
        "WK140/M100/WK140" to mapOf("Flute_B" to 5073.0, "Flute_C" to 5160.0),
        "W140/M135/K150" to mapOf("Flute_B" to 5093.0, "Flute_C" to 5218.0),
        "WK140/M125/K125" to mapOf("Flute_B" to 4614.0, "Flute_C" to 4705.0),
        "K200/M100/K135" to mapOf("Flute_B" to 4589.0, "Flute_C" to 4704.0),
        "K125/M135/K110" to mapOf("Flute_B" to 4045.0, "Flute_C" to 4171.0),
        "K110/M135/K110" to mapOf("Flute_B" to 3899.0, "Flute_C" to 4026.0),
        "K200/M150/M150" to mapOf("Flute_B" to 5251.0, "Flute_C" to 5390.0),
        "K275/M135/M135" to mapOf("Flute_B" to 5672.0, "Flute_C" to 5797.0),
        "M135/M135/M90" to mapOf("Flute_B" to 3793.0, "Flute_C" to 3919.0),
        "K200/M150/K135" to mapOf("Flute_B" to 5210.0, "Flute_C" to 5350.0),
        "K200/M150//K150" to mapOf("Flute_B" to 5356.0, "Flute_C" to 5495.0),
        "K150/M100/M135" to mapOf("Flute_B" to 3992.0, "Flute_C" to 4084.0),
        "K135/M125/K110" to mapOf("Flute_B" to 4011.0, "Flute_C" to 4127.0),
        "K200/M125/K150" to mapOf("Flute_B" to 5001.0, "Flute_C" to 5093.0),
        "M135/M125/M100" to mapOf("Flute_B" to 3765.0, "Flute_C" to 3882.0),
        "M100/M150/M100" to mapOf("Flute_B" to 3749.0, "Flute_C" to 3889.0),
        "K200/M150/K125" to mapOf("Flute_B" to 5113.0, "Flute_C" to 5253.0),
        "WK140/M90/K110" to mapOf("Flute_B" to 4007.0, "Flute_C" to 4088.0),
        "WK140/M125/K150" to mapOf("Flute_B" to 4948.0, "Flute_C" to 5063.0),
        "WK140/M90/M90" to mapOf("Flute_B" to 3724.0, "Flute_C" to 3806.0),
        "K275/M135/K200" to mapOf("Flute_B" to 6413.0, "Flute_C" to 6536.0),

        // Double Wall (Flute BC only)
        "M100/M100/M100/M100/M100" to mapOf("Flute_BC" to 5403.0),
        "K110/M100/M100/M100/M100" to mapOf("Flute_BC" to 5608.0),
        "K110/M100/M100/M100/K110" to mapOf("Flute_BC" to 5817.0),
        "K125/M100/M100/M100/M100" to mapOf("Flute_BC" to 5750.0),
        "K125/M100/M100/M100/K125" to mapOf("Flute_BC" to 6108.0),
        "K135/M100/M100/M100/M100" to mapOf("Flute_BC" to 5845.0),
        "K135/M100/M100/M100/K125" to mapOf("Flute_BC" to 6205.0),
        "K135/M100/M100/M100/K135" to mapOf("Flute_BC" to 6302.0),
        "K150/M100/M100/M100/M100" to mapOf("Flute_BC" to 5988.0),
        "K150/M100/M100/M100/K125" to mapOf("Flute_BC" to 6350.0),
        "K150/M100/M100/M100/K135" to mapOf("Flute_BC" to 6447.0),
        "K150/M100/M100/M100/K150" to mapOf("Flute_BC" to 6592.0),
        "K200/M100/M100/M100/M100" to mapOf("Flute_BC" to 6463.0),
        "K200/M100/M100/M100/K125" to mapOf("Flute_BC" to 6835.0),
        "K200/M100/M100/M100/K135" to mapOf("Flute_BC" to 6932.0),
        "K200/M100/M100/M100/K150" to mapOf("Flute_BC" to 7077.0),
        "K200/M100/M100/M100/K200" to mapOf("Flute_BC" to 7562.0),
        "K275/M100/M100/M100/M100" to mapOf("Flute_BC" to 7224.0),
        "K275/M100/M100/M100/K125" to mapOf("Flute_BC" to 7611.0),
        "K275/M100/M100/M100/K135" to mapOf("Flute_BC" to 7709.0),
        "K275/M100/M100/M100/K150" to mapOf("Flute_BC" to 7855.0),
        "K275/M100/M100/M100/K200" to mapOf("Flute_BC" to 8343.0),
        "K275/M100/M100/M100/K275" to mapOf("Flute_BC" to 9133.0),
        "K125/M100/M100/M100/K110" to mapOf("Flute_BC" to 5962.0),
        "M135/M135/M135/M135/M135" to mapOf("Flute_BC" to 7293.0),
        "M135/M100/M100/M100/M135" to mapOf("Flute_BC" to 6055.0),
        "M135/M125/M125/M125/M135" to mapOf("Flute_BC" to 6955.0),
        "K150/M125/M125/M125/K150" to mapOf("Flute_BC" to 7492.0),
        "K135/M125/M125/M125/K135" to mapOf("Flute_BC" to 7202.0)
    )

    val ALL_SUBSTANCES = PRICE_LIST.keys.toList().sorted()

    fun parseSubstance(substance: String): List<Int> {
        if (substance.isBlank()) return emptyList()
        return substance.split("/").mapNotNull { part ->
            val digits = part.replace(Regex("[A-Za-z]"), "")
            digits.toIntOrNull()
        }
    }

    fun calculateGrammage(substance: String, flute: String): Double {
        val paperWeights = parseSubstance(substance)
        if (paperWeights.isEmpty()) return 0.0

        // Single Wall e.g., 125/110/125 for B flute
        if (paperWeights.size == 3 && (flute == "B" || flute == "C")) {
            val liner1 = paperWeights[0]
            val gramFlute = paperWeights[1]
            val liner2 = paperWeights[2]
            val takeup = if (flute == "B") FLUTE_TAKEUP_FACTORS["B"] ?: 1.35 else FLUTE_TAKEUP_FACTORS["C"] ?: 1.43
            return liner1 + (gramFlute * takeup) + liner2
        }

        // Double Wall e.g., 150/120/110/120/150 for BC flute
        if (paperWeights.size == 5 && flute == "BC") {
            val liner1 = paperWeights[0]
            val gramFlute1 = paperWeights[1]
            val liner2 = paperWeights[2]
            val gramFlute2 = paperWeights[3]
            val liner3 = paperWeights[4]
            return liner1 + (gramFlute1 * (FLUTE_TAKEUP_FACTORS["B"] ?: 1.35)) + liner2 + (gramFlute2 * (FLUTE_TAKEUP_FACTORS["C"] ?: 1.43)) + liner3
        }

        // Fallback for other cases
        var totalGrammage = 0.0
        for (i in paperWeights.indices) {
            if (i % 2 == 1) { // Flute layer
                if (flute == "B" || flute == "C") {
                    totalGrammage += paperWeights[i] * (FLUTE_TAKEUP_FACTORS[flute] ?: 1.0)
                } else if (flute == "BC") {
                    val takeup = if (i == 1) FLUTE_TAKEUP_FACTORS["B"] ?: 1.35 else FLUTE_TAKEUP_FACTORS["C"] ?: 1.43
                    totalGrammage += paperWeights[i] * takeup
                } else {
                    totalGrammage += paperWeights[i]
                }
            } else { // Liner layer
                totalGrammage += paperWeights[i]
            }
        }
        return totalGrammage
    }

    fun calculateTonnage(
        panjang: Double, // in mm
        lebar: Double,   // in mm
        substance: String,
        flute: String,
        quantity: Double
    ): Double {
        if (panjang <= 0.0 || lebar <= 0.0 || quantity <= 0.0 || substance.isBlank() || flute.isBlank()) return 0.0

        val grammage = calculateGrammage(substance, flute)
        if (grammage == 0.0) return 0.0

        val areaInM2 = (panjang / 1000.0) * (lebar / 1000.0)
        val weightPerSheetInKg = (grammage * areaInM2) / 1000.0
        val totalWeightInKg = weightPerSheetInKg * quantity
        val totalWeightInTons = totalWeightInKg / 1000.0

        return totalWeightInTons
    }

    fun calculatePrice(
        panjang: Double,
        lebar: Double,
        substance: String,
        flute: String,
        diskon: Double
    ): Double? {
        if (panjang <= 0.0 || lebar <= 0.0 || substance.isBlank() || flute.isBlank()) {
            return 0.0
        }

        val fluteKey = "Flute_${flute.uppercase()}"
        val priceData = PRICE_LIST[substance.uppercase()]

        if (priceData == null || !priceData.containsKey(fluteKey)) {
            return null // Not found
        }

        val hargaPerMeter = priceData[fluteKey] ?: return null
        val hargaTotal = (panjang * lebar / 1000000.0) * hargaPerMeter

        val diskonValue = if (diskon.isNaN()) 0.0 else diskon
        // Divisor fixed to 100.0 to represent percentage discount correctly (e.g. 6% discount is 6/100).
        val hargaSetelahDiskon = hargaTotal * (1.0 - diskonValue / 100.0)

        return Math.round(hargaSetelahDiskon).toDouble()
    }

    fun hitungOut(lebar: Double): Int {
        if (lebar < 315.0) {
            return 7
        }
        if (lebar > 2480.0) {
            return 0
        }
        return floor(2480.0 / lebar).toInt()
    }

    fun calculateMOQ(
        panjang: Double,
        lebar: Double
    ): Double {
        if (panjang <= 0.0 || lebar <= 0.0) {
            return 0.0
        }
        val out = hitungOut(lebar)
        if (out == 0) return Double.POSITIVE_INFINITY
        val moq = ceil((500000.0 / panjang) * out)
        return moq
    }
}
