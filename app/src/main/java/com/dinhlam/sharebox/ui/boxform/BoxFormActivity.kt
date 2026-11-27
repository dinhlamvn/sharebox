package com.dinhlam.sharebox.ui.boxform

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import com.dinhlam.sharebox.R
import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.base.ComposeStateActivity
import com.dinhlam.sharebox.base.StateManager
import com.dinhlam.sharebox.common.AppExtras
import com.dinhlam.sharebox.extensions.showToast
import com.dinhlam.sharebox.extensions.takeIfNotNullOrBlank
import com.dinhlam.sharebox.helper.UserHelper
import com.dinhlam.sharebox.router.Router
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class BoxFormActivity : ComposeStateActivity<BoxFormState>() {
    private val viewModel: BoxFormStateViewModel by viewModels()

    override val stateManager: StateManager<BoxFormState>
        get() = viewModel.stateManager

    @Inject
    lateinit var router: Router

    @Inject
    lateinit var userHelper: UserHelper

    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(), ::handleSignInResult
    )

    private val passcodeResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val selectedPasscode =
                    result.data?.getStringExtra(AppExtras.EXTRA_PASSCODE).takeIfNotNullOrBlank()
                        ?: return@registerForActivityResult
                viewModel.setBoxPasscode(selectedPasscode)
            }
        }

    @Composable
    override fun ContentView() {
        BoxFormScreen(
            viewModel,
            onBack = { onBackPressedDispatcher.onBackPressed() },
            onSave = ::onSave,
            onUsePasscodeChanged = viewModel::toggleUsePasscode,
            onTogglePasscodeVisibility = viewModel::togglePasscodeVisibility,
            onSelectPasscode = { passcodeResultLauncher.launch(router.passcodeIntent(this)) },
            onManageMembers = {
                if (userHelper.isSignedIn()) {
                    manageBoxMembers()
                } else {
                    showToast(R.string.require_sign_in_to_manage_member)
                    signInLauncher.launch(router.signIn(true))
                }
            },
        )
    }

    override fun onStateChanged(state: BoxFormState) {

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onChange(BoxFormState::asyncLoadSave) { asyncLoad ->
            if (asyncLoad is AsyncLoad.Success) {
                setResult(
                    Activity.RESULT_OK,
                    Intent().putExtra(AppExtras.EXTRA_BOX_ID, asyncLoad.value.boxId)
                )
                finish()
            } else if (asyncLoad is AsyncLoad.Failed) {
                showToast(asyncLoad.error.message)
            }
        }
    }

    private fun handleSignInResult(result: ActivityResult) {
        if (result.resultCode == Activity.RESULT_OK) manageBoxMembers()
    }

    private fun manageBoxMembers() {
        val boxId = getState(BoxFormState::currentBoxDetail)?.boxId
            ?: return showToast(R.string.no_box_selected)
        startActivity(router.boxMembers(this, boxId))
    }

    private fun onSave(name: String, description: String) {
        if (getState(BoxFormState::asyncLoadSave) is AsyncLoad.Loading) return
        val state = stateManager.currentState
        if (state.isUsePasscode && state.boxPasscode?.length != 6 &&
            state.currentBoxDetail?.isHasPasscode != true
        ) {
            showToast(R.string.require_input_passcode)
            return
        }
        viewModel.saveBox(name, description)
    }
}
