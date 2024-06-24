import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.savory.R
import com.example.savory.models.User

@Composable
fun ProfileStats(profile: User, ownRecipesCount: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        StatItem(stringResource(R.string.recipes), ownRecipesCount.toString(), icon = null)
        StatItem(stringResource(R.string.followers), profile.followersCount.toString(), icon = null)
        StatItem(stringResource(R.string.following), profile.followingCount.toString(), icon = null)
    }
}