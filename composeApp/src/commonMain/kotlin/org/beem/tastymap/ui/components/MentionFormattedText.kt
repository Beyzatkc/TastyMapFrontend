package org.beem.tastymap.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import org.beem.tastymap.ui.theme.LocalCustomColors

@Composable
fun MentionFormattedText(
    text: String,
    onMentionClick: (String) -> Unit = {}
) {
    val customColors = LocalCustomColors.current
    val regex = remember { Regex("@([A-Za-z0-9_.]+)") }

    val annotatedString = remember(text, customColors) {
        buildAnnotatedString {
            var lastIndex = 0

            regex.findAll(text).forEach { matchResult ->
                append(text.substring(lastIndex, matchResult.range.first))

                val username = matchResult.groupValues[1]
                withLink(
                    LinkAnnotation.Clickable(
                        tag = "MENTION",
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = customColors.gourmetOrange,
                                fontWeight = FontWeight.Bold
                            )
                        ),
                        linkInteractionListener = {
                            onMentionClick(username)
                        }
                    )
                ) {
                    append(matchResult.value)
                }

                lastIndex = matchResult.range.last + 1
            }
            append(text.substring(lastIndex))
        }
    }

    Text(
        text = annotatedString,
        style = MaterialTheme.typography.bodyMedium.copy(color = customColors.textPrimary)
    )
}