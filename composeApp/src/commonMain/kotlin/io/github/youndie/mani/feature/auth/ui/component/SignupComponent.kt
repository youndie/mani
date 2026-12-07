package io.github.youndie.mani.feature.auth.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.youndie.mani.feature.auth.domain.AuthUseCase
import io.github.youndie.mani.feature.auth.domain.SignupUseCase
import io.github.youndie.mani.feature.auth.ui.AuthViewModel
import io.github.youndie.mani.feature.auth.ui.model.AuthComponentUiState
import org.koin.compose.module.rememberKoinModules
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

@Composable
fun SignupComponent(onNavigateBack: () -> Unit, onSuccess: () -> Unit) {
    rememberKoinModules {
        listOf(
            module {
                singleOf(::SignupUseCase).bind<AuthUseCase>()
                viewModelOf(::AuthViewModel)
            },
        )
    }

    val viewModel = koinViewModel<AuthViewModel>()
    val state = viewModel.observe.collectAsStateWithLifecycle()

    val currentOnSuccess by rememberUpdatedState(onSuccess)
    LaunchedEffect(state.value.success) {
        if (state.value.success) {
            currentOnSuccess()
        }
    }

    Column(
        modifier = Modifier
            .wrapContentWidth()
            .padding(top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        IconButton(
            onNavigateBack,
            modifier = Modifier.padding(vertical = 16.dp),
        ) {
            Icon(Icons.Default.Close, "Close")
        }
        AuthComponentImpl(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            state = AuthComponentUiState(
                title = "Sign up",
                username = state.value.username,
                password = state.value.password,
                buttonText = "Create",
                errorMessage = state.value.errorMessage,
                loading = state.value.loading,
            ),
            onUsernameChanged = viewModel::onUsernameChanged,
            onPasswordChanged = viewModel::onPasswordChanged,
            onButtonClicked = viewModel::onLoginClicked,
        )
        Spacer(Modifier.height(128.dp))
    }
}
