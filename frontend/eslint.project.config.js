import baseConfig from './eslint.config.js'

export default [
  ...baseConfig,
  {
    rules: {
      // These effects intentionally synchronize remote data and selected task props.
      'react-hooks/set-state-in-effect': 'off',
    },
  },
]
