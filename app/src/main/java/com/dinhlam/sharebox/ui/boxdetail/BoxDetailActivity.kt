package com.dinhlam.sharebox.ui.boxdetail

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.addCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import com.dinhlam.sharebox.R
import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.base.ComposeStateActivity
import com.dinhlam.sharebox.base.StateManager
import com.dinhlam.sharebox.common.AppExtras
import com.dinhlam.sharebox.extensions.openShare
import com.dinhlam.sharebox.extensions.showToast
import com.dinhlam.sharebox.helper.ShareHelper
import com.dinhlam.sharebox.model.ShareDetail
import com.dinhlam.sharebox.router.Router
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class BoxDetailActivity : ComposeStateActivity<BoxDetailState>() {

    private var passcodePromptPending = false

    @Composable
    override fun ContentView() {
        BoxDetailScreen(
            viewModel,
            onBack = { onBackPressedDispatcher.onBackPressed() },
            onEdit = {
                getState(BoxDetailState::boxDetail)?.let { box ->
                    editBoxResultLauncher.launch(router.boxForm(this, box.boxId))
                }
            },
            onDelete = ::confirmDeleteBox,
            onTransfer = {
                if (!getState(BoxDetailState::requirePasscode)) {
                    val id = getState(BoxDetailState::boxDetail)?.boxId
                    startActivity(
                        Intent(
                            this,
                            com.dinhlam.sharebox.ui.transfer.TransferActivity::class.java
                        ).putExtra(AppExtras.EXTRA_BOX_ID, id)
                    )
                }
            },
            onRefresh = viewModel::refresh,
            onOpenShare = ::openShare,
            onShowMore = ::showMore,
        )
    }

    private val viewModel: BoxDetailStateViewModel by viewModels()

    override val stateManager: StateManager<BoxDetailState>
        get() = viewModel.stateManager

    private val editBoxResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.getStringExtra(AppExtras.EXTRA_BOX_ID)?.let { id ->
                    viewModel.reloadBoxDetail(id)
                }
            }
        }

    private val passcodeConfirmResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            passcodePromptPending = false
            if (result.resultCode == Activity.RESULT_OK) {
                viewModel.unlock()
            } else {
                showToast(R.string.error_require_passcode)
                finish()
            }
        }

    override fun onStateChanged(state: BoxDetailState) = Unit

    @Inject
    lateinit var router: Router

    @Inject
    lateinit var shareHelper: ShareHelper


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        passcodePromptPending = savedInstanceState?.getBoolean("passcodePromptPending") == true

        onBackPressedDispatcher.addCallback {
            setResult(
                RESULT_OK, Intent().putExtra(
                    AppExtras.EXTRA_BOX_DETAIL, getState(BoxDetailState::boxDetail)
                )
            )
            finish()
        }

        onChange(BoxDetailState::boxDetail) { boxDetail ->
            if (boxDetail == null) {
                return@onChange
            }
            val isRequirePasscode = getState(BoxDetailState::requirePasscode)
            if (!isRequirePasscode || passcodePromptPending) return@onChange
            if (boxDetail.isHasPasscode) {
                passcodePromptPending = true
                val intent = router.passcodeIntent(
                    this, boxDetail.passcode,
                    desc = getString(
                        R.string.dialog_bookmark_collection_picker_verify_passcode,
                        boxDetail.boxName
                    ),
                )
                passcodeConfirmResultLauncher.launch(intent)
            } else {
                viewModel.unlock()
            }
        }

        onChange(BoxDetailState::asyncLoadDeleteBox) { asyncLoad ->
            if (asyncLoad is AsyncLoad.Success && asyncLoad.value) {
                setResult(Activity.RESULT_OK)
                finish()
            } else if (asyncLoad.completed) {
                showToast(R.string.error_delete_box)
            }
        }
    }

    private fun showMore(share: ShareDetail) {
        shareHelper.showMore(this, share, viewModel::refresh)
    }

    private fun confirmDeleteBox() {
        MaterialAlertDialogBuilder(this).setTitle(R.string.dialog_confirm)
            .setMessage(R.string.confirm_delete_box)
            .setPositiveButton(R.string.delete) { _, _ ->
                viewModel.deleteBox()
            }.setNegativeButton(R.string.cancel, null).show()
    }

    private fun openShare(shareDetail: ShareDetail) {
        openShare(supportFragmentManager, shareDetail, router, shareHelper)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("passcodePromptPending", passcodePromptPending)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }
}
