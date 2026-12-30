package com.example.match55plus

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Läget för notiser på telefonen
class NoticeSwitch(
    val enabled: Boolean,

    // Telefonen säger nej till notiser från appen
    val denied: Boolean,
    val onChange: (Boolean) -> Unit
)

// Telefonens egen del av notiserna. Null när telefonen inte har stöd för dem än.
typealias Notices = @Composable () -> NoticeSwitch

// Raden där man slår på och av notiser
@Composable
internal fun NoticeRow(notices: Notices) {
    val switch = notices()
    Surface(color = Bordeaux, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.clip(RoundedCornerShape(18.dp))
                .toggleable(switch.enabled, role = Role.Switch, onValueChange = switch.onChange)
                .heightIn(min = 76.dp).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Notiser", color = Cream, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (switch.denied) {
                        "Telefonen tillåter inte notiser från appen. Ändra det i telefonens inställningar."
                    } else {
                        "Säger till om nya matchningar och meddelanden, utan namn. Det kan dröja ungefär en kvart."
                    },
                    color = DustyRose, fontSize = 15.sp, lineHeight = 21.sp
                )
            }
            Switch(
                checked = switch.enabled,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Burgundy, checkedTrackColor = RoseGold,
                    uncheckedThumbColor = DustyRose, uncheckedTrackColor = Burgundy,
                    uncheckedBorderColor = DustyRose
                )
            )
        }
    }
}
