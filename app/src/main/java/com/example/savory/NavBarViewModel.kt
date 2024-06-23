import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class NavBarViewModel : ViewModel() {
    private val _isNavBarVisible = MutableLiveData(true)
    val isNavBarVisible: LiveData<Boolean> = _isNavBarVisible

    fun setNavBarVisible(isVisible: Boolean) {
        _isNavBarVisible.value = isVisible
    }
}
