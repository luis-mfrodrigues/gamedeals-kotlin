package upca.example.gamedeals.ui.dealdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import upca.example.gamedeals.models.Deal
import upca.example.gamedeals.ui.theme.GameDealsTheme

@Composable
fun DealDetailView(
    deal: Deal?,
    modifier: Modifier = Modifier
) {
    if (deal == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Deal não encontrado")
        }
        return
    }

    val uriHandler = LocalUriHandler.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AsyncImage(
            model = deal.thumb,
            contentDescription = deal.title,
            placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            contentScale = ContentScale.Fit
        )

        Text(
            text = deal.title,
            style = MaterialTheme.typography.headlineSmall
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${deal.salePrice} $",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "${deal.normalPrice} $",
                style = MaterialTheme.typography.titleMedium,
                textDecoration = TextDecoration.LineThrough
            )
            Text(
                text = "-${deal.savings.toDoubleOrNull()?.toInt() ?: 0}%",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Button(
            onClick = {
                uriHandler.openUri("https://www.cheapshark.com/redirect?dealID=${deal.dealID}")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ver promoção na loja")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DealDetailViewPreview() {
    GameDealsTheme {
        DealDetailView(
            deal = Deal("1", "Jogo de Exemplo", "4.99", "19.99", "75.01", "")
        )
    }
}