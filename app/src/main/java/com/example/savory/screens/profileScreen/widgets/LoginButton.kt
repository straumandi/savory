import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.savory.R

@Composable
fun FollowButton(isFollowing: Boolean, onFollowToggle: () -> Unit) {
    Button(
        onClick = onFollowToggle,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isFollowing) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primary,
            contentColor = if (isFollowing) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimary
        ),
        border = if (isFollowing) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Text(text = if (isFollowing) stringResource(R.string.following) else stringResource(R.string.follow))
    }
}